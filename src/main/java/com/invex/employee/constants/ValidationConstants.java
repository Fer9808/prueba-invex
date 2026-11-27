package com.invex.employee.constants;

public final class ValidationConstants {

    public static final int NAME_MAX_LENGTH = 50;
    public static final int JOB_TITLE_MAX_LENGTH = 100;
    public static final int SEARCH_MIN_LENGTH = 2;
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 100;

    public static final String NAME_REGEX = "^[\\p{L}][\\p{L} '\\-]*$";

    public static final String NAME_PATTERN_MESSAGE = "must contain only letters, spaces, apostrophes or hyphens";
    public static final String AT_LEAST_ONE_FIELD_MESSAGE = "at least one field must be provided";
    public static final String EMPLOYEES_REQUIRED_MESSAGE = "at least one employee is required";
    public static final String EMPLOYEES_LIMIT_MESSAGE =
            "no more than " + ApiConstants.MAX_EMPLOYEES_PER_REQUEST + " employees are allowed per request";

    private ValidationConstants() {
    }
}
