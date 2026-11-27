package com.invex.employee.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeOpenApi(@Value("${info.app.version:1.0.0}") String version) {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Service API")
                        .description("REST microservice to manage employees")
                        .version(version)
                        .contact(new Contact().name("Employee Service Team"))
                        .license(new License().name("Private")));
    }
}
