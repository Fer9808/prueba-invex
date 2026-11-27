package com.invex.employee.logging;

import static com.invex.employee.constants.TraceConstants.CORRELATION_ID_HEADER;
import static com.invex.employee.constants.TraceConstants.CORRELATION_ID_MDC_KEY;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    @DisplayName("propagates a valid correlation id from the request")
    void propagatesIncomingId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CORRELATION_ID_HEADER, "abc-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> idDuringRequest = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> idDuringRequest.set(MDC.get(CORRELATION_ID_MDC_KEY)));

        assertThat(idDuringRequest.get()).isEqualTo("abc-123");
        assertThat(response.getHeader(CORRELATION_ID_HEADER)).isEqualTo("abc-123");
        assertThat(MDC.get(CORRELATION_ID_MDC_KEY)).isNull();
    }

    @Test
    @DisplayName("generates a new id when the incoming one is missing or unsafe")
    void replacesUnsafeId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CORRELATION_ID_HEADER, "bad\nid");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> { });

        String generated = response.getHeader(CORRELATION_ID_HEADER);
        assertThat(UUID.fromString(generated)).isNotNull();
    }
}
