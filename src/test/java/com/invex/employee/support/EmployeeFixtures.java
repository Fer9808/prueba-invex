package com.invex.employee.support;

import com.invex.employee.domain.Employee;
import com.invex.employee.domain.Sex;
import com.invex.employee.dto.EmployeeRequest;
import com.invex.employee.dto.EmployeeResponse;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class EmployeeFixtures {

    public static final LocalDate TODAY = LocalDate.of(2025, 6, 15);
    public static final Clock FIXED_CLOCK = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    public static final LocalDate BIRTH_DATE = LocalDate.of(1995, 3, 15);
    public static final int AGE = 30;
    public static final LocalDateTime CREATED_AT = LocalDateTime.of(2025, 6, 15, 10, 30, 0);

    private EmployeeFixtures() {
    }

    public static EmployeeRequest.EmployeeRequestBuilder validRequest() {
        return EmployeeRequest.builder()
                .firstName("Juan")
                .middleName("Carlos")
                .paternalSurname("Perez")
                .maternalSurname("Lopez")
                .age(AGE)
                .sex(Sex.MALE)
                .birthDate(BIRTH_DATE)
                .jobTitle("Software Engineer");
    }

    public static Employee.EmployeeBuilder employee(Long id) {
        return Employee.builder()
                .id(id)
                .firstName("Juan")
                .middleName("Carlos")
                .paternalSurname("Perez")
                .maternalSurname("Lopez")
                .age(AGE)
                .sex(Sex.MALE)
                .birthDate(BIRTH_DATE)
                .jobTitle("Software Engineer")
                .createdAt(CREATED_AT)
                .active(true);
    }

    public static EmployeeResponse response(Long id) {
        return EmployeeResponse.builder()
                .id(id)
                .firstName("Juan")
                .middleName("Carlos")
                .paternalSurname("Perez")
                .maternalSurname("Lopez")
                .age(AGE)
                .sex(Sex.MALE)
                .birthDate(BIRTH_DATE)
                .jobTitle("Software Engineer")
                .createdAt(CREATED_AT)
                .active(true)
                .build();
    }
}
