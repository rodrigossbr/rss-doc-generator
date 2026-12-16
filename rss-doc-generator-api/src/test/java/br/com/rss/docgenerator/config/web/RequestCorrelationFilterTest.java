package br.com.rss.docgenerator.config.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestCorrelationFilterTest {

    private final RequestCorrelationFilter filter = new RequestCorrelationFilter();

    @Test
    void shouldPreserveValidHeaderAndGenerateUuidForInvalidOrMissingHeader() throws Exception {
        MockHttpServletRequest validReq = new MockHttpServletRequest();
        validReq.addHeader(RequestCorrelationFilter.REQUEST_ID_HEADER, "  trace-123.ok_1  ");
        MockHttpServletResponse validRes = new MockHttpServletResponse();
        filter.doFilter(validReq, validRes, new MockFilterChain());
        assertThat(validRes.getHeader(RequestCorrelationFilter.REQUEST_ID_HEADER)).isEqualTo("trace-123.ok_1");
        assertThat(MDC.get(RequestCorrelationFilter.MDC_REQUEST_ID_KEY)).isNull();

        MockHttpServletRequest invalidReq = new MockHttpServletRequest();
        invalidReq.addHeader(RequestCorrelationFilter.REQUEST_ID_HEADER, "bad header with spaces!");
        MockHttpServletResponse invalidRes = new MockHttpServletResponse();
        filter.doFilter(invalidReq, invalidRes, new MockFilterChain());
        assertThat(invalidRes.getHeader(RequestCorrelationFilter.REQUEST_ID_HEADER))
                .isNotBlank()
                .isNotEqualTo("bad header with spaces!");

        MockHttpServletRequest missingReq = new MockHttpServletRequest();
        MockHttpServletResponse missingRes = new MockHttpServletResponse();
        filter.doFilter(missingReq, missingRes, new MockFilterChain());
        assertThat(missingRes.getHeader(RequestCorrelationFilter.REQUEST_ID_HEADER)).isNotBlank();
    }
}
