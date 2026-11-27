package com.invex.employee.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.invex.employee.repository.EmployeeRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeApiIntegrationTest {

    private static final RequestPostProcessor READER = httpBasic("reader", "reader-test-pwd");
    private static final RequestPostProcessor ADMIN = httpBasic("admin", "admin-test-pwd");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("full lifecycle: create, read, search, update and delete")
    void lifecycle() throws Exception {
        String body = "[" + employeeJson("Juan", 30) + "," + employeeJson("Maria", 25) + "]";

        String created = mockMvc.perform(post("/employees").with(ADMIN)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].createdAt", notNullValue()))
                .andExpect(jsonPath("$[0].active", is(true)))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).get(0).get("id").asLong();

        mockMvc.perform(get("/employees").with(READER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/employees/search").param("name", "MAR").with(READER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Maria")));

        mockMvc.perform(put("/employees/" + id).with(ADMIN)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"jobTitle\":\"Tech Lead\",\"active\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle", is("Tech Lead")))
                .andExpect(jsonPath("$.active", is(false)))
                .andExpect(jsonPath("$.firstName", is("Juan")));

        mockMvc.perform(delete("/employees/" + id).with(ADMIN))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/employees/" + id).with(READER))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("bulk creation is atomic: one invalid employee rolls back the whole batch")
    void bulkCreationIsAtomic() throws Exception {
        String inconsistentAge = employeeJson("Maria", 25).replace("\"age\":25", "\"age\":70");
        String body = "[" + employeeJson("Juan", 30) + "," + inconsistentAge + "]";

        mockMvc.perform(post("/employees").with(ADMIN).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(get("/employees").with(READER))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("requests without valid credentials get 401 with a JSON body")
    void unauthorized() throws Exception {
        mockMvc.perform(get("/employees").header("X-Correlation-Id", "trace-401"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("X-Correlation-Id", "trace-401"))
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.correlationId", is("trace-401")));

        mockMvc.perform(get("/employees").with(httpBasic("admin", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("readers cannot modify employees")
    void readerIsForbiddenToWrite() throws Exception {
        mockMvc.perform(post("/employees").with(READER)
                        .contentType(MediaType.APPLICATION_JSON).content(employeeJson("Juan", 30)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", is("You do not have permission to perform this operation")));

        mockMvc.perform(delete("/employees/1").with(READER))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("health check and API docs are public, and security headers are sent")
    void publicEndpointsAndHeaders() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().exists("Content-Security-Policy"));

        String docs = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode paths = objectMapper.readTree(docs).get("paths");
        org.assertj.core.api.Assertions.assertThat(paths.has("/employees/search")).isTrue();
    }

    private static String employeeJson(String firstName, int age) {
        String birthDate = LocalDate.now().minusYears(age).minusDays(1)
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        return """
                {"firstName":"%s","paternalSurname":"Perez","age":%d,"sex":"FEMALE",
                 "birthDate":"%s","jobTitle":"Analyst"}
                """.formatted(firstName, age, birthDate);
    }
}
