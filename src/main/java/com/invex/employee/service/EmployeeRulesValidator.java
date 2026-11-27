package com.invex.employee.service;

import com.invex.employee.domain.Employee;
import com.invex.employee.exception.AgeMismatchException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeRulesValidator {

    private final Clock clock;

    public void validate(Employee employee) {
        int expectedAge = Period.between(employee.getBirthDate(), LocalDate.now(clock)).getYears();
        if (employee.getAge() != expectedAge) {
            throw new AgeMismatchException(employee.getAge(), employee.getBirthDate(), expectedAge);
        }
    }
}
