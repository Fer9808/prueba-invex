package com.invex.employee.logging;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@RequiredArgsConstructor
public class RequestLoggingFilter extends OncePerRequestFilter {

    static final String MASK = "****";

    private final LoggingProperties properties;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return properties.excludedPaths().stream().anyMatch(request.getRequestURI()::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long start = System.nanoTime();
        String method = LogSanitizer.sanitize(request.getMethod());
        String uri = LogSanitizer.sanitize(request.getRequestURI());

        if (properties.headersEnabled()) {
            log.info("Incoming request {} {} headers={}", method, uri, describeHeaders(request));
        } else {
            log.info("Incoming request {} {}", method, uri);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            log.info("Completed request {} {} status={} durationMs={}", method, uri, response.getStatus(), elapsedMs);
        }
    }

    String describeHeaders(HttpServletRequest request) {
        return Collections.list(request.getHeaderNames()).stream()
                .map(name -> LogSanitizer.sanitize(name) + "=" + headerValue(request, name))
                .collect(Collectors.joining(", ", "{", "}"));
    }

    private String headerValue(HttpServletRequest request, String name) {
        return properties.maskedHeaders().contains(name.toLowerCase(Locale.ROOT))
                ? MASK
                : LogSanitizer.sanitize(request.getHeader(name));
    }
}
