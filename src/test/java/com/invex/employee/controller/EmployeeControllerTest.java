package com.invex.employee.controller;

import static com.invex.employee.support.EmployeeFixtures.response;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.invex.employee.dto.EmployeeUpdateRequest;
import com.invex.employee.exception.AgeMismatchException;
import com.invex.employee.exception.EmployeeNotFoundException;
import com.invex.employee.service.EmployeeService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(EmployeeController.class)
@ActiveProfiles("test")
@WithMockUser(roles = {"USER", "ADMIN"})
class EmployeeControllerTest {

    private static final String BASE = "/employees";

    private static final String VALID_EMPLOYEE = """
            {"firstName":"Juan","middleName":"Carlos","paternalSurname":"Perez","maternalSurname":"Lopez",
             "age":30,"sex":"MALE","birthDate":"15-03-1995","jobTitle":"Software Engineer"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService service;

    @Test
    @DisplayName("GET /employees returns 200 with the list")
    void findAll() throws Exception {
        given(service.findAll()).willReturn(List.of(response(1L), response(2L)));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].birthDate", is("15-03-1995")))
                .andExpect(jsonPath("$[0].createdAt", is("15-06-2025 10:30:00")));
    }

    @Test
    @DisplayName("GET /employees/{id} returns 200 when found")
    void findById() throws Exception {
        given(service.findById(1L)).willReturn(response(1L));

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.firstName", is("Juan")));
    }

    @Test
    @DisplayName("GET /employees/{id} returns 404 when missing")
    void findByIdNotFound() throws Exception {
        given(service.findById(99L)).willThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(get(BASE + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Employee with id 99 was not found")))
                .andExpect(jsonPath("$.path", is("/employees/99")));
    }

    @Test
    @DisplayName("GET /employees/{id} returns 400 for a non numeric id")
    void findByIdInvalidType() throws Exception {
        mockMvc.perform(get(BASE + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Invalid value for parameter 'id'")));
    }

    @Test
    @DisplayName("GET /employees/{id} returns 400 for a non positive id")
    void findByIdNegative() throws Exception {
        mockMvc.perform(get(BASE + "/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field", is("id")));
        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST /employees creates several employees and returns 201")
    void createSeveral() throws Exception {
        given(service.createAll(anyList())).willReturn(List.of(response(1L), response(2L)));

        mockMvc.perform(json(post(BASE), "[" + VALID_EMPLOYEE + "," + VALID_EMPLOYEE + "]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("POST /employees also accepts a single object")
    void createSingleObject() throws Exception {
        given(service.createAll(anyList())).willReturn(List.of(response(1L)));

        mockMvc.perform(json(post(BASE), VALID_EMPLOYEE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].id", is(1)));
    }

    @Test
    @DisplayName("POST /employees returns 400 with the invalid fields of each element")
    void createInvalid() throws Exception {
        String invalid = """
                [{"firstName":"","paternalSurname":"Perez1","age":10,"sex":"MALE",
                  "birthDate":"15-03-1995","jobTitle":"Dev"}]
                """;

        mockMvc.perform(json(post(BASE), invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Request validation failed")))
                .andExpect(jsonPath("$.violations[*].field").value(org.hamcrest.Matchers.containsInAnyOrder(
                        "[0].age", "[0].firstName", "[0].firstName", "[0].paternalSurname")));
        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST /employees returns 400 for an empty list")
    void createEmpty() throws Exception {
        mockMvc.perform(json(post(BASE), "[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].message", is("at least one employee is required")));
    }

    @Test
    @DisplayName("POST /employees returns 400 for a wrong date format")
    void createWrongDateFormat() throws Exception {
        mockMvc.perform(json(post(BASE), VALID_EMPLOYEE.replace("15-03-1995", "1995-03-15")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Malformed JSON request or invalid field value")));
    }

    @Test
    @DisplayName("POST /employees returns 400 for unknown properties")
    void createUnknownProperty() throws Exception {
        mockMvc.perform(json(post(BASE), VALID_EMPLOYEE.replace("{", "{\"id\":5,")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /employees returns 422 when a business rule is broken")
    void createBusinessRule() throws Exception {
        given(service.createAll(anyList()))
                .willThrow(new AgeMismatchException(40, LocalDate.of(1995, 3, 15), 30));

        mockMvc.perform(json(post(BASE), VALID_EMPLOYEE))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message", is("Age 40 does not match birth date 15-03-1995 (expected 30)")));
    }

    @Test
    @DisplayName("POST /employees returns 415 for a non JSON payload")
    void createUnsupportedMediaType() throws Exception {
        mockMvc.perform(post(BASE).with(csrf()).contentType(MediaType.TEXT_PLAIN).content("hello"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @DisplayName("POST /employees returns 409 on a data integrity violation")
    void createConflict() throws Exception {
        given(service.createAll(anyList())).willThrow(new DataIntegrityViolationException("constraint"));

        mockMvc.perform(json(post(BASE), VALID_EMPLOYEE))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("PUT /employees/{id} updates partially and returns 200")
    void update() throws Exception {
        given(service.update(eq(1L), any(EmployeeUpdateRequest.class))).willReturn(response(1L));

        mockMvc.perform(json(put(BASE + "/1"), "{\"jobTitle\":\"Tech Lead\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
        verify(service).update(1L, EmployeeUpdateRequest.builder().jobTitle("Tech Lead").build());
    }

    @Test
    @DisplayName("PUT /employees/{id} returns 400 when no field is provided")
    void updateEmpty() throws Exception {
        mockMvc.perform(json(put(BASE + "/1"), "{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field", is("empty")))
                .andExpect(jsonPath("$.violations[0].message", is("at least one field must be provided")));
    }

    @Test
    @DisplayName("PUT /employees/{id} returns 404 when the employee does not exist")
    void updateNotFound() throws Exception {
        given(service.update(eq(99L), any())).willThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(json(put(BASE + "/99"), "{\"active\":false}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /employees/{id} returns 204")
    void deleteEmployee() throws Exception {
        mockMvc.perform(delete(BASE + "/1").with(csrf()))
                .andExpect(status().isNoContent());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("DELETE /employees/{id} returns 404 when the employee does not exist")
    void deleteNotFound() throws Exception {
        willThrow(new EmployeeNotFoundException(99L)).given(service).delete(99L);

        mockMvc.perform(delete(BASE + "/99").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH /employees/{id} returns 405")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(json(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(BASE + "/1"),
                        "{}"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("GET /employees/search returns 200 with the matches")
    void search() throws Exception {
        given(service.searchByName("jua")).willReturn(List.of(response(1L)));

        mockMvc.perform(get(BASE + "/search").param("name", "jua"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("GET /employees/search returns 400 when the term is missing or too short")
    void searchInvalid() throws Exception {
        mockMvc.perform(get(BASE + "/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Required parameter 'name' is missing")));
        mockMvc.perform(get(BASE + "/search").param("name", "j"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field", is("name")));
    }

    @Test
    @DisplayName("unexpected errors return 500 without internal details")
    void unexpectedError() throws Exception {
        given(service.findAll()).willThrow(new IllegalStateException("db password is secret"));

        mockMvc.perform(get(BASE))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message", is("An unexpected error occurred")));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder, String body) {
        return builder.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
