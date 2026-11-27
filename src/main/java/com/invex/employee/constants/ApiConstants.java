package com.invex.employee.constants;

public final class ApiConstants {

    public static final String EMPLOYEES_PATH = "/employees";
    public static final String ID_PATH = "/{id}";
    public static final String SEARCH_PATH = "/search";
    public static final String NAME_PARAM = "name";

    public static final String DATE_PATTERN = "dd-MM-yyyy";
    public static final String DATE_TIME_PATTERN = "dd-MM-yyyy HH:mm:ss";

    public static final int MAX_EMPLOYEES_PER_REQUEST = 100;

    private ApiConstants() {
    }
}
