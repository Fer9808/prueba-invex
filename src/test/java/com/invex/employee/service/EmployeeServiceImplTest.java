package com.invex.employee.service;

import static com.invex.employee.support.EmployeeFixtures.employee;
import static com.invex.employee.support.EmployeeFixtures.response;
import static com.invex.employee.support.EmployeeFixtures.validRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.invex.employee.domain.Employee;
import com.invex.employee.dto.EmployeeRequest;
import com.invex.employee.dto.EmployeeResponse;
import com.invex.employee.dto.EmployeeUpdateRequest;
import com.invex.employee.exception.AgeMismatchException;
import com.invex.employee.exception.EmployeeNotFoundException;
import com.invex.employee.mapper.EmployeeMapper;
import com.invex.employee.repository.EmployeeRepository;
import com.invex.employee.support.EmployeeFixtures;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    private static final Long ID = 1L;
    private static final Long UNKNOWN_ID = 99L;

    @Mock
    private EmployeeRepository repository;

    @Spy
    private EmployeeMapper mapper = new EmployeeMapper();

    @Spy
    private EmployeeRulesValidator rulesValidator = new EmployeeRulesValidator(EmployeeFixtures.FIXED_CLOCK);

    @InjectMocks
    private EmployeeServiceImpl service;

    @Captor
    private ArgumentCaptor<List<Employee>> employeesCaptor;

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        @DisplayName("returns every employee ordered by id")
        void returnsAll() {
            given(repository.findAll(any(Sort.class))).willReturn(List.of(employee(1L).build(), employee(2L).build()));

            assertThat(service.findAll()).extracting(EmployeeResponse::id).containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("returns an empty list when there are no employees")
        void returnsEmpty() {
            given(repository.findAll(any(Sort.class))).willReturn(List.of());

            assertThat(service.findAll()).isEmpty();
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("returns the employee when it exists")
        void found() {
            given(repository.findById(ID)).willReturn(Optional.of(employee(ID).build()));

            assertThat(service.findById(ID)).isEqualTo(response(ID));
        }

        @Test
        @DisplayName("throws EmployeeNotFoundException when it does not exist")
        void notFound() {
            given(repository.findById(UNKNOWN_ID)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.findById(UNKNOWN_ID))
                    .isInstanceOf(EmployeeNotFoundException.class)
                    .hasMessage("Employee with id 99 was not found");
        }
    }

    @Nested
    @DisplayName("createAll")
    class CreateAll {

        @Test
        @DisplayName("stores all employees in a single batch")
        void createsSeveral() {
            List<EmployeeRequest> requests = List.of(validRequest().build(), validRequest().firstName("Ana").build());
            given(repository.saveAll(anyList())).willReturn(List.of(employee(1L).build(), employee(2L).build()));

            List<EmployeeResponse> created = service.createAll(requests);

            verify(repository).saveAll(employeesCaptor.capture());
            assertThat(employeesCaptor.getValue()).extracting(Employee::getFirstName).containsExactly("Juan", "Ana");
            assertThat(created).extracting(EmployeeResponse::id).containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("stores nothing when one of the employees breaks a business rule")
        void atomicOnBusinessError() {
            List<EmployeeRequest> requests = List.of(validRequest().build(), validRequest().age(50).build());

            assertThatThrownBy(() -> service.createAll(requests)).isInstanceOf(AgeMismatchException.class);
            verify(repository, never()).saveAll(anyList());
        }
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("updates only the provided fields")
        void partialUpdate() {
            Employee existing = employee(ID).build();
            given(repository.findById(ID)).willReturn(Optional.of(existing));
            given(repository.save(existing)).willReturn(existing);

            EmployeeResponse updated = service.update(ID, EmployeeUpdateRequest.builder().jobTitle("Tech Lead").build());

            assertThat(updated.jobTitle()).isEqualTo("Tech Lead");
            assertThat(updated.firstName()).isEqualTo("Juan");
        }

        @Test
        @DisplayName("validates business rules on the merged employee")
        void validatesMergedState() {
            given(repository.findById(ID)).willReturn(Optional.of(employee(ID).build()));
            EmployeeUpdateRequest request = EmployeeUpdateRequest.builder().birthDate(LocalDate.of(1980, 1, 1)).build();

            assertThatThrownBy(() -> service.update(ID, request)).isInstanceOf(AgeMismatchException.class);
            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("throws EmployeeNotFoundException for an unknown id")
        void notFound() {
            given(repository.findById(UNKNOWN_ID)).willReturn(Optional.empty());
            EmployeeUpdateRequest request = EmployeeUpdateRequest.builder().active(false).build();

            assertThatThrownBy(() -> service.update(UNKNOWN_ID, request))
                    .isInstanceOf(EmployeeNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("deletes an existing employee")
        void deletes() {
            Employee existing = employee(ID).build();
            given(repository.findById(ID)).willReturn(Optional.of(existing));

            service.delete(ID);

            verify(repository).delete(existing);
        }

        @Test
        @DisplayName("throws EmployeeNotFoundException and deletes nothing for an unknown id")
        void notFound() {
            given(repository.findById(UNKNOWN_ID)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.delete(UNKNOWN_ID)).isInstanceOf(EmployeeNotFoundException.class);
            verify(repository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("searchByName")
    class SearchByName {

        @Test
        @DisplayName("trims the term and delegates to the repository")
        void searches() {
            given(repository.searchByName("jua")).willReturn(List.of(employee(ID).build()));

            assertThat(service.searchByName("  jua ")).extracting(EmployeeResponse::id).containsExactly(ID);
        }
    }
}
