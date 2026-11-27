package com.invex.employee.constants;

import java.util.List;

public final class SecurityConstants {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final List<String> PUBLIC_PATHS = List.of(
            "/actuator/health/**",
            "/actuator/info",
            "/v3/api-docs/**",
            "/v3/api-docs.yaml",
            "/swagger-ui/**",
            "/swagger-ui.html");

    public static final String CONTENT_SECURITY_POLICY = "default-src 'self'; img-src 'self' data:; "
            + "style-src 'self' 'unsafe-inline'; frame-ancestors 'none'; form-action 'self'";

    public static final String UNAUTHORIZED_MESSAGE = "Authentication is required to access this resource";
    public static final String FORBIDDEN_MESSAGE = "You do not have permission to perform this operation";

    private SecurityConstants() {
    }
}
