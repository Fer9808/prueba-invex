package com.invex.employee.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BASIC_AUTH = "basicAuth";

    @Bean
    public OpenAPI employeeOpenApi(@Value("${info.app.version:1.0.0}") String version) {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Service API")
                        .description("REST microservice to manage employees. "
                                + "Readers (ROLE_USER) can query; administrators (ROLE_ADMIN) can also modify.")
                        .version(version)
                        .contact(new Contact().name("Employee Service Team"))
                        .license(new License().name("Private")))
                .components(new Components().addSecuritySchemes(BASIC_AUTH,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH));
    }
}
