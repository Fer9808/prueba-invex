package com.invex.employee.security;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;
import org.springframework.validation.annotation.Validated;

@Validated
@ConstructorBinding
@ConfigurationProperties(prefix = "app.security.users")
public record SecurityUsersProperties(@Valid @NotNull Credentials reader, @Valid @NotNull Credentials admin) {

    public record Credentials(@NotBlank String username, @NotBlank @Size(min = 12, max = 72) String password) {

        @Override
        public String toString() {
            return "Credentials[username=" + username + ", password=****]";
        }
    }
}
