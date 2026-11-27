package com.invex.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employee.constants.ApiConstants;
import com.invex.employee.domain.Sex;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
@Schema(description = "Registered employee")
public record EmployeeResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Juan") String firstName,
        @Schema(example = "Carlos") String middleName,
        @Schema(example = "Perez") String paternalSurname,
        @Schema(example = "Lopez") String maternalSurname,
        @Schema(example = "30") Integer age,
        @Schema(example = "MALE") Sex sex,
        @Schema(type = "string", example = "15-03-1995")
        @JsonFormat(pattern = ApiConstants.DATE_PATTERN) LocalDate birthDate,
        @Schema(example = "Software Engineer") String jobTitle,
        @Schema(type = "string", example = "27-11-2026 10:15:30")
        @JsonFormat(pattern = ApiConstants.DATE_TIME_PATTERN) LocalDateTime createdAt,
        @Schema(example = "true") Boolean active) {
}
