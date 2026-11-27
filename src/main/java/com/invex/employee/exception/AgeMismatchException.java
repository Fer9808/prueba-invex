package com.invex.employee.exception;

import com.invex.employee.constants.ApiConstants;
import com.invex.employee.constants.ErrorMessages;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AgeMismatchException extends BusinessRuleException {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(ApiConstants.DATE_PATTERN);

    public AgeMismatchException(int age, LocalDate birthDate, int expectedAge) {
        super(String.format(ErrorMessages.AGE_MISMATCH, age, FORMATTER.format(birthDate), expectedAge));
    }
}
