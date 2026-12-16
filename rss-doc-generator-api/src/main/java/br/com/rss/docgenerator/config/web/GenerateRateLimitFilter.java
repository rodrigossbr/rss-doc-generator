package br.com.rss.docgenerator.config.web;

import br.com.rss.docgenerator.config.properties.RateLimitProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class GenerateRateLimitFilter extends OncePerRequestFilter {

    public static final String RATE_LIMIT_HEADER = "X-RateLimit-Limit";
    public static final String RATE_LIMIT_REMAINING_HEADER = "X-RateLimit-Remaining";
    private static final String TARGET_PATH = "/api/v1/documents/generate";

    private final RateLimitProperties properties;
    private final Clock clock;
    private final JsonMapper jsonMapper;
    private final ConcurrentHashMap<String, Deque<Long>> requestWindows = new ConcurrentHashMap<>();

    @Autowired
    public GenerateRateLimitFilter(RateLimitProperties properties) {
        this(properties, Clock.systemUTC());
    }

    GenerateRateLimitFilter(RateLimitProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.jsonMapper = JsonMapper.builder().build();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !properties.enabled()
                || !HttpMethod.POST.matches(request.getMethod())
                || !TARGET_PATH.equals(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String clientKey = resolveClientIp(request);
        long nowMillis = clock.millis();
        long windowMillis = Math.max(1000L, properties.window().toMillis());
        long cutoffMillis = nowMillis - windowMillis;

        evictExpiredClientsIfNeeded(cutoffMillis);

        Deque<Long> timestamps = requestWindows.computeIfAbsent(clientKey, _ -> new ArrayDeque<>());
        int remaining;
        long retryAfterSeconds = 0;
        boolean allowed;

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoffMillis) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= properties.maxRequests()) {
                allowed = false;
                remaining = 0;
                Long oldest = timestamps.peekFirst();
                long waitMs = oldest != null ? Math.max(1000L, (oldest + windowMillis) - nowMillis) : windowMillis;
                retryAfterSeconds = (waitMs + 999L) / 1000L;
            } else {
                timestamps.addLast(nowMillis);
                allowed = true;
                remaining = Math.max(0, properties.maxRequests() - timestamps.size());
            }
        }

        response.setHeader(RATE_LIMIT_HEADER, String.valueOf(properties.maxRequests()));
        response.setHeader(RATE_LIMIT_REMAINING_HEADER, String.valueOf(remaining));

        if (!allowed) {
            writeRateLimitExceededResponse(response, retryAfterSeconds);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void evictExpiredClientsIfNeeded(long cutoffMillis) {
        if (requestWindows.size() < properties.maxTrackedClients()) {
            return;
        }
        requestWindows.entrySet().removeIf(entry -> {
            Deque<Long> deque = entry.getValue();
            synchronized (deque) {
                while (!deque.isEmpty() && deque.peekFirst() <= cutoffMillis) {
                    deque.pollFirst();
                }
                return deque.isEmpty();
            }
        });
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (properties.trustForwardedHeaders()) {
            String forwardedFor = request.getHeader("X-Forwarded-For");
            if (forwardedFor != null && !forwardedFor.isBlank()) {
                int commaIdx = forwardedFor.indexOf(',');
                String firstIp = commaIdx > 0 ? forwardedFor.substring(0, commaIdx) : forwardedFor;
                if (!firstIp.isBlank()) {
                    return firstIp.trim();
                }
            }
        }
        String remoteAddr = request.getRemoteAddr();
        return (remoteAddr != null && !remoteAddr.isBlank()) ? remoteAddr : "unknown";
    }

    private void writeRateLimitExceededResponse(HttpServletResponse response, long retryAfterSeconds)
            throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.TOO_MANY_REQUESTS,
                "Limite de requisições de geração excedido. Tente novamente em " + retryAfterSeconds + " segundo(s)."
        );
        problem.setTitle("Limite de Requisições Excedido");
        problem.setProperty("timestamp", Instant.now(clock));
        String requestId = MDC.get(RequestCorrelationFilter.MDC_REQUEST_ID_KEY);
        if (requestId != null) {
            problem.setProperty("requestId", requestId);
        }

        response.getWriter().write(jsonMapper.writeValueAsString(problem));
    }
}
