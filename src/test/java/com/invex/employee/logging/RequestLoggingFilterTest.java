package com.invex.employee.logging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@ExtendWith(OutputCaptureExtension.class)
class RequestLoggingFilterTest {

    private static final Set<String> MASKED = Set.of("authorization", "cookie");
    private static final Set<String> EXCLUDED = Set.of("/actuator");

    @Test
    @DisplayName("logs headers masking the sensitive ones, plus status and duration")
    void logsHeadersMasked(CapturedOutput output) throws Exception {
        RequestLoggingFilter filter = new RequestLoggingFilter(new LoggingProperties(true, MASKED, EXCLUDED));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/employees");
        request.addHeader("Authorization", "Basic c2VjcmV0");
        request.addHeader("User-Agent", "JUnit");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> ((MockHttpServletResponse) res).setStatus(200));

        assertThat(output)
                .contains("Incoming request GET /employees")
                .contains("Authorization=****")
                .contains("User-Agent=JUnit")
                .contains("Completed request GET /employees status=200")
                .doesNotContain("c2VjcmV0");
    }

    @Test
    @DisplayName("omits headers when disabled")
    void headersDisabled(CapturedOutput output) throws Exception {
        RequestLoggingFilter filter = new RequestLoggingFilter(new LoggingProperties(false, MASKED, EXCLUDED));
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/employees/1");
        request.addHeader("User-Agent", "JUnit");

        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> { });

        assertThat(output).contains("Incoming request DELETE /employees/1").doesNotContain("headers=");
    }

    @Test
    @DisplayName("skips excluded paths such as health probes")
    void skipsExcludedPaths() {
        RequestLoggingFilter filter = new RequestLoggingFilter(new LoggingProperties(true, MASKED, EXCLUDED));

        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/actuator/health"))).isTrue();
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/employees"))).isFalse();
    }
}
