package com.invex.employee.constants;

public final class ErrorMessages {

    public static final String EMPLOYEE_NOT_FOUND = "Employee with id %d was not found";
    public static final String AGE_MISMATCH = "Age %d does not match birth date %s (expected %d)";
    public static final String VALIDATION_FAILED = "Request validation failed";
    public static final String MALFORMED_REQUEST = "Malformed JSON request or invalid field value";
    public static final String INVALID_PARAMETER = "Invalid value for parameter '%s'";
    public static final String MISSING_PARAMETER = "Required parameter '%s' is missing";
    public static final String DATA_CONFLICT = "The request conflicts with the current state of the data";
    public static final String METHOD_NOT_ALLOWED = "HTTP method %s is not supported for this resource";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Content type %s is not supported";
    public static final String UNEXPECTED_ERROR = "An unexpected error occurred";

    private ErrorMessages() {
    }
}
