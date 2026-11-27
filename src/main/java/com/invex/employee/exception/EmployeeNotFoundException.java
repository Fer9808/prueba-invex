package com.invex.employee.exception;

import com.invex.employee.constants.ErrorMessages;

public class EmployeeNotFoundException extends ResourceNotFoundException {

    private static final long serialVersionUID = 1L;

    public EmployeeNotFoundException(Long id) {
        super(String.format(ErrorMessages.EMPLOYEE_NOT_FOUND, id));
    }
}
