package br.com.rss.docgenerator.config.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rss.docgenerator.config.properties.RateLimitProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class GenerateRateLimitFilterTest {

    @Test
    void shouldAllowRequestsWithinLimitAndRejectOverflowWith429AndRetryAfter() throws Exception {
        AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2026-12-16T12:00:00Z"));
        Clock clock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return now.get();
            }
        };

        RateLimitProperties props = new RateLimitProperties(true, 2, Duration.ofSeconds(60), 100, false);
        GenerateRateLimitFilter filter = new GenerateRateLimitFilter(props, clock);

        for (int i = 0; i < 2; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
            req.setRemoteAddr("203.0.113.10");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, new MockFilterChain());
            assertThat(res.getStatus()).isEqualTo(HttpStatus.OK.value());
        }

        MDC.put(RequestCorrelationFilter.MDC_REQUEST_ID_KEY, "req-429");
        try {
            MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
            blockedReq.setRemoteAddr("203.0.113.10");
            MockHttpServletResponse blockedRes = new MockHttpServletResponse();
            filter.doFilter(blockedReq, blockedRes, new MockFilterChain());

            assertThat(blockedRes.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
            assertThat(blockedRes.getHeader("Retry-After")).isNotBlank();
            assertThat(blockedRes.getHeader(GenerateRateLimitFilter.RATE_LIMIT_REMAINING_HEADER)).isEqualTo("0");
            assertThat(blockedRes.getContentAsString())
                    .contains("Limite de Requisições Excedido")
                    .contains("req-429");
        } finally {
            MDC.clear();
        }

        // Avança além da janela de 60s -> volta a permitir
        now.set(now.get().plusSeconds(61));
        MockHttpServletRequest recoveredReq = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
        recoveredReq.setRemoteAddr("203.0.113.10");
        MockHttpServletResponse recoveredRes = new MockHttpServletResponse();
        filter.doFilter(recoveredReq, recoveredRes, new MockFilterChain());
        assertThat(recoveredRes.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    void shouldIgnoreSpoofedXForwardedForHeaderWhenNotTrusted() throws Exception {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-16T12:00:00Z"), ZoneOffset.UTC);
        RateLimitProperties props = new RateLimitProperties(true, 1, Duration.ofSeconds(60), 100, false);
        GenerateRateLimitFilter filter = new GenerateRateLimitFilter(props, fixedClock);

        MockHttpServletRequest firstReq = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
        firstReq.setRemoteAddr("198.51.100.5");
        firstReq.addHeader("X-Forwarded-For", "1.1.1.1");
        MockHttpServletResponse firstRes = new MockHttpServletResponse();
        filter.doFilter(firstReq, firstRes, new MockFilterChain());
        assertThat(firstRes.getStatus()).isEqualTo(HttpStatus.OK.value());

        MockHttpServletRequest spoofedReq = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
        spoofedReq.setRemoteAddr("198.51.100.5");
        spoofedReq.addHeader("X-Forwarded-For", "2.2.2.2");
        MockHttpServletResponse spoofedRes = new MockHttpServletResponse();
        filter.doFilter(spoofedReq, spoofedRes, new MockFilterChain());
        assertThat(spoofedRes.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
    }

    @Test
    void shouldUseXForwardedForSkipOtherPathsAndEvictStaleClients() throws Exception {
        AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2026-12-16T12:00:00Z"));
        Clock clock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return now.get();
            }
        };

        // Desabilitado e outras rotas não filtradas
        GenerateRateLimitFilter disabledFilter = new GenerateRateLimitFilter(
                new RateLimitProperties(false, 1, Duration.ofSeconds(60), 100, false));
        assertThat(disabledFilter.shouldNotFilter(new MockHttpServletRequest("POST", "/api/v1/documents/generate")))
                .isTrue();

        RateLimitProperties props = new RateLimitProperties(true, 1, Duration.ofSeconds(60), 2, true);
        GenerateRateLimitFilter filter = new GenerateRateLimitFilter(props, clock);
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/api/v1/documents/generate"))).isTrue();
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("POST", "/api/v1/templates"))).isTrue();

        // Trusted X-Forwarded-For com vírgula, sem vírgula, em branco e remoteAddr nulo/em branco
        MockHttpServletRequest clientA = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
        clientA.setRemoteAddr("10.0.0.1");
        clientA.addHeader("X-Forwarded-For", "198.51.100.10, 10.0.0.1");
        filter.doFilter(clientA, new MockHttpServletResponse(), new MockFilterChain());

        MockHttpServletRequest clientB = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
        clientB.setRemoteAddr("10.0.0.1");
        clientB.addHeader("X-Forwarded-For", "198.51.100.20");
        filter.doFilter(clientB, new MockHttpServletResponse(), new MockFilterChain());

        // Avança janela e dispara evicção de clientes expirados (maxTrackedClients = 2)
        now.set(now.get().plusSeconds(61));
        MockHttpServletRequest clientC = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
        clientC.setRemoteAddr("");
        clientC.addHeader("X-Forwarded-For", "   ");
        MockHttpServletResponse resC = new MockHttpServletResponse();
        filter.doFilter(clientC, resC, new MockFilterChain());
        assertThat(resC.getStatus()).isEqualTo(HttpStatus.OK.value());

        MockHttpServletRequest clientD = new MockHttpServletRequest("POST", "/api/v1/documents/generate");
        clientD.setRemoteAddr(null);
        clientD.addHeader("X-Forwarded-For", " , 10.0.0.1");
        MockHttpServletResponse resD = new MockHttpServletResponse();
        filter.doFilter(clientD, resD, new MockFilterChain());
        assertThat(resD.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
    }
}
