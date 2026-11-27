package com.invex.employee.service;

import static com.invex.employee.support.EmployeeFixtures.FIXED_CLOCK;
import static com.invex.employee.support.EmployeeFixtures.employee;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.invex.employee.domain.Employee;
import com.invex.employee.exception.AgeMismatchException;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EmployeeRulesValidatorTest {

    private final EmployeeRulesValidator validator = new EmployeeRulesValidator(FIXED_CLOCK);

    @Test
    @DisplayName("accepts an age consistent with the birth date")
    void acceptsConsistentAge() {
        assertThatCode(() -> validator.validate(employee(1L).build())).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "birthday {0} -> age {1}")
    @CsvSource({"2000-06-15, 25", "2000-06-16, 24", "2000-06-14, 25"})
    @DisplayName("computes the age taking into account whether the birthday already passed")
    void handlesBirthdayBoundaries(LocalDate birthDate, int age) {
        Employee employee = employee(1L).birthDate(birthDate).age(age).build();

        assertThatCode(() -> validator.validate(employee)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("rejects an age that does not match the birth date")
    void rejectsInconsistentAge() {
        Employee employee = employee(1L).age(40).build();

        assertThatThrownBy(() -> validator.validate(employee))
                .isInstanceOf(AgeMismatchException.class)
                .hasMessage("Age 40 does not match birth date 15-03-1995 (expected 30)");
    }
}
