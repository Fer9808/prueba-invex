package com.invex.employee.controller;

import static com.invex.employee.constants.ApiConstants.MAX_EMPLOYEES_PER_REQUEST;
import static com.invex.employee.constants.ValidationConstants.EMPLOYEES_LIMIT_MESSAGE;
import static com.invex.employee.constants.ValidationConstants.EMPLOYEES_REQUIRED_MESSAGE;
import static com.invex.employee.constants.ValidationConstants.NAME_MAX_LENGTH;
import static com.invex.employee.constants.ValidationConstants.SEARCH_MIN_LENGTH;

import com.invex.employee.dto.EmployeeRequest;
import com.invex.employee.dto.EmployeeResponse;
import com.invex.employee.dto.EmployeeUpdateRequest;
import com.invex.employee.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import org.springframework.http.ResponseEntity;

@Tag(name = "Employees", description = "Employee management operations")
@ApiResponse(responseCode = "401", description = "Missing or invalid credentials",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "500", description = "Unexpected error",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public interface EmployeeApi {

    @Operation(summary = "List all employees")
    @ApiResponse(responseCode = "200", description = "Employees found",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class))))
    ResponseEntity<List<EmployeeResponse>> findAll();

    @Operation(summary = "Get an employee by id")
    @ApiResponse(responseCode = "200", description = "Employee found")
    @ApiResponse(responseCode = "400", description = "Invalid id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    ResponseEntity<EmployeeResponse> findById(@Parameter(description = "Employee id", example = "1") @Positive Long id);

    @Operation(summary = "Create one or several employees",
            description = "Accepts a JSON array (or a single object). The operation is atomic: "
                    + "if any employee is invalid, none is stored.")
    @ApiResponse(responseCode = "201", description = "Employees created",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class))))
    @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Insufficient permissions",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Business rule violated (e.g. age does not match birth date)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    ResponseEntity<List<EmployeeResponse>> create(
            @NotEmpty(message = EMPLOYEES_REQUIRED_MESSAGE)
            @Size(max = MAX_EMPLOYEES_PER_REQUEST, message = EMPLOYEES_LIMIT_MESSAGE)
            List<@Valid EmployeeRequest> requests);

    @Operation(summary = "Update all or some fields of an employee")
    @ApiResponse(responseCode = "200", description = "Employee updated")
    @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Insufficient permissions",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Business rule violated",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    ResponseEntity<EmployeeResponse> update(@Parameter(description = "Employee id", example = "1") @Positive Long id,
                                            @Valid EmployeeUpdateRequest request);

    @Operation(summary = "Delete an employee by id")
    @ApiResponse(responseCode = "204", description = "Employee deleted")
    @ApiResponse(responseCode = "403", description = "Insufficient permissions",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    ResponseEntity<Void> delete(@Parameter(description = "Employee id", example = "1") @Positive Long id);

    @Operation(summary = "Search employees by name",
            description = "Case-insensitive partial match on first name, middle name or surnames")
    @ApiResponse(responseCode = "200", description = "Matching employees (possibly empty)",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class))))
    @ApiResponse(responseCode = "400", description = "Invalid search term",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    ResponseEntity<List<EmployeeResponse>> searchByName(
            @Parameter(description = "Full or partial name", example = "jua")
            @NotBlank @Size(min = SEARCH_MIN_LENGTH, max = NAME_MAX_LENGTH) String name);
}
