package com.invex.employee.logging;

import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConstructorBinding
@ConfigurationProperties(prefix = "app.logging")
public record LoggingProperties(
        @DefaultValue("true") boolean headersEnabled,
        @DefaultValue({"authorization", "cookie", "set-cookie", "proxy-authorization", "x-api-key"})
        Set<String> maskedHeaders,
        @DefaultValue("/actuator") Set<String> excludedPaths) {

    public LoggingProperties {
        maskedHeaders = Set.copyOf(maskedHeaders);
        excludedPaths = Set.copyOf(excludedPaths);
    }
}
