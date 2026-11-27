package com.invex.employee.logging;

import java.util.Optional;

public final class LogSanitizer {

    private static final int MAX_LENGTH = 256;
    private static final String CONTROL_CHARS = "[\\p{Cntrl}]";

    private LogSanitizer() {
    }

    public static String sanitize(String value) {
        return Optional.ofNullable(value)
                .map(text -> text.replaceAll(CONTROL_CHARS, "_"))
                .map(text -> text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) + "..." : text)
                .orElse("");
    }
}
