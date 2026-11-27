package com.invex.employee.mapper;

import static com.invex.employee.support.EmployeeFixtures.CREATED_AT;
import static com.invex.employee.support.EmployeeFixtures.employee;
import static com.invex.employee.support.EmployeeFixtures.validRequest;
import static org.assertj.core.api.Assertions.assertThat;

import com.invex.employee.domain.Employee;
import com.invex.employee.domain.Sex;
import com.invex.employee.dto.EmployeeResponse;
import com.invex.employee.dto.EmployeeUpdateRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = new EmployeeMapper();

    @Test
    @DisplayName("maps a request to an entity normalizing whitespace and defaulting active to true")
    void toEntity() {
        Employee entity = mapper.toEntity(validRequest()
                .firstName("  Juan  ")
                .middleName("   ")
                .jobTitle("Software    Engineer")
                .build());

        assertThat(entity.getId()).isNull();
        assertThat(entity.getFirstName()).isEqualTo("Juan");
        assertThat(entity.getMiddleName()).isNull();
        assertThat(entity.getJobTitle()).isEqualTo("Software Engineer");
        assertThat(entity.getActive()).isTrue();
    }

    @Test
    @DisplayName("keeps an explicit inactive flag")
    void toEntityInactive() {
        assertThat(mapper.toEntity(validRequest().active(false).build()).getActive()).isFalse();
    }

    @Test
    @DisplayName("maps every entity field to the response")
    void toResponse() {
        EmployeeResponse response = mapper.toResponse(employee(7L).build());

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.firstName()).isEqualTo("Juan");
        assertThat(response.maternalSurname()).isEqualTo("Lopez");
        assertThat(response.sex()).isEqualTo(Sex.MALE);
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);
        assertThat(response.active()).isTrue();
    }

    @Test
    @DisplayName("applies only the fields present in a partial update")
    void applyPartialUpdate() {
        Employee entity = employee(1L).build();

        mapper.applyUpdate(entity, EmployeeUpdateRequest.builder().jobTitle(" Tech Lead ").active(false).build());

        assertThat(entity.getJobTitle()).isEqualTo("Tech Lead");
        assertThat(entity.getActive()).isFalse();
        assertThat(entity.getFirstName()).isEqualTo("Juan");
        assertThat(entity.getAge()).isEqualTo(30);
        assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    }
}
