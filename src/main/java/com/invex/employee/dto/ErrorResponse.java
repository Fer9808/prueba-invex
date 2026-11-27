package com.invex.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employee.constants.ApiConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

@Builder
@Schema(description = "Error details")
public record ErrorResponse(
        @JsonFormat(pattern = ApiConstants.DATE_TIME_PATTERN) LocalDateTime timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Not Found") String error,
        @Schema(example = "Employee with id 10 was not found") String message,
        @Schema(example = "/employees/10") String path,
        @Schema(example = "4f1c2b0e-8d1e-4a43-9a0e-3c8c3f1d2a77") String correlationId,
        List<FieldViolation> violations) {

    @Schema(description = "Invalid field")
    public record FieldViolation(
            @Schema(example = "firstName") String field,
            @Schema(example = "must not be blank") String message) {
    }
}
