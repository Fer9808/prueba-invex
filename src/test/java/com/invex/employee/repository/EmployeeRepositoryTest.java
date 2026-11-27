package com.invex.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.invex.employee.domain.Employee;
import com.invex.employee.domain.Sex;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.saveAll(List.of(
                employee("Juan", "Carlos", "Perez", "Lopez"),
                employee("Maria", null, "Gonzalez", "Juarez"),
                employee("Pedro", null, "Ramirez", null)));
    }

    @Test
    @DisplayName("persists the creation timestamp and active flag automatically")
    void savesAuditFields() {
        Employee saved = repository.saveAndFlush(employee("Ana", null, "Torres", null));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getActive()).isTrue();
    }

    @Test
    @DisplayName("searches by partial name ignoring case across all name fields")
    void searchByName() {
        assertThat(repository.searchByName("JUA"))
                .extracting(Employee::getFirstName)
                .containsExactly("Juan", "Maria");
        assertThat(repository.searchByName("carl"))
                .extracting(Employee::getFirstName)
                .containsExactly("Juan");
        assertThat(repository.searchByName("zzz")).isEmpty();
    }

    private static Employee employee(String first, String middle, String paternal, String maternal) {
        return Employee.builder()
                .firstName(first)
                .middleName(middle)
                .paternalSurname(paternal)
                .maternalSurname(maternal)
                .age(30)
                .sex(Sex.MALE)
                .birthDate(LocalDate.now().minusYears(30))
                .jobTitle("Developer")
                .build();
    }
}
