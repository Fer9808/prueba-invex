package com.invex.employee.logging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LogSanitizerTest {

    @Test
    @DisplayName("replaces control characters to prevent forged log lines")
    void removesLineBreaks() {
        assertThat(LogSanitizer.sanitize("value\r\nFAKE LOG ENTRY")).isEqualTo("value__FAKE LOG ENTRY");
    }

    @Test
    @DisplayName("truncates very long values and handles null")
    void truncatesAndHandlesNull() {
        assertThat(LogSanitizer.sanitize("a".repeat(300))).hasSize(259).endsWith("...");
        assertThat(LogSanitizer.sanitize(null)).isEmpty();
    }
}
