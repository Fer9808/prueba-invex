package com.invex.employee.security;

import static com.invex.employee.constants.ApiConstants.EMPLOYEES_PATH;
import static com.invex.employee.constants.SecurityConstants.CONTENT_SECURITY_POLICY;
import static com.invex.employee.constants.SecurityConstants.FORBIDDEN_MESSAGE;
import static com.invex.employee.constants.SecurityConstants.PUBLIC_PATHS;
import static com.invex.employee.constants.SecurityConstants.ROLE_ADMIN;
import static com.invex.employee.constants.SecurityConstants.ROLE_USER;
import static com.invex.employee.constants.SecurityConstants.UNAUTHORIZED_MESSAGE;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(SecurityUsersProperties.class)
public class SecurityConfig {

    private static final String EMPLOYEES_PATTERN = EMPLOYEES_PATH + "/**";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ErrorResponseWriter errorWriter)
            throws Exception {
        http
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeHttpRequests(auth -> auth
                        .antMatchers(PUBLIC_PATHS.toArray(String[]::new)).permitAll()
                        .antMatchers(HttpMethod.GET, EMPLOYEES_PATH, EMPLOYEES_PATTERN).hasAnyRole(ROLE_USER, ROLE_ADMIN)
                        .antMatchers(HttpMethod.POST, EMPLOYEES_PATH).hasRole(ROLE_ADMIN)
                        .antMatchers(HttpMethod.PUT, EMPLOYEES_PATTERN).hasRole(ROLE_ADMIN)
                        .antMatchers(HttpMethod.DELETE, EMPLOYEES_PATTERN).hasRole(ROLE_ADMIN)
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint((request, response, ex) ->
                        errorWriter.write(request, response, HttpStatus.UNAUTHORIZED, UNAUTHORIZED_MESSAGE)))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint((request, response, ex) ->
                                errorWriter.write(request, response, HttpStatus.UNAUTHORIZED, UNAUTHORIZED_MESSAGE))
                        .accessDeniedHandler((request, response, ex) ->
                                errorWriter.write(request, response, HttpStatus.FORBIDDEN, FORBIDDEN_MESSAGE)))
                .headers(headers -> headers
                        .contentSecurityPolicy(CONTENT_SECURITY_POLICY)
                        .and()
                        .referrerPolicy(ReferrerPolicy.NO_REFERRER)
                        .and()
                        .frameOptions().deny()
                        .httpStrictTransportSecurity().includeSubDomains(true).maxAgeInSeconds(31_536_000));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(SecurityUsersProperties users, PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername(users.reader().username())
                        .password(encoder.encode(users.reader().password()))
                        .roles(ROLE_USER)
                        .build(),
                User.withUsername(users.admin().username())
                        .password(encoder.encode(users.admin().password()))
                        .roles(ROLE_ADMIN)
                        .build());
    }
}
