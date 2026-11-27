package com.invex.employee.dto;

import static com.invex.employee.constants.ValidationConstants.JOB_TITLE_MAX_LENGTH;
import static com.invex.employee.constants.ValidationConstants.MAX_AGE;
import static com.invex.employee.constants.ValidationConstants.MIN_AGE;
import static com.invex.employee.constants.ValidationConstants.NAME_MAX_LENGTH;
import static com.invex.employee.constants.ValidationConstants.NAME_PATTERN_MESSAGE;
import static com.invex.employee.constants.ValidationConstants.NAME_REGEX;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employee.constants.ApiConstants;
import com.invex.employee.domain.Sex;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.Builder;

@Builder
@Schema(description = "Employee to be registered")
public record EmployeeRequest(

        @Schema(example = "Juan")
        @NotBlank @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String firstName,

        @Schema(example = "Carlos")
        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String middleName,

        @Schema(example = "Perez")
        @NotBlank @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String paternalSurname,

        @Schema(example = "Lopez")
        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String maternalSurname,

        @Schema(example = "30")
        @NotNull @Min(MIN_AGE) @Max(MAX_AGE)
        Integer age,

        @Schema(example = "MALE")
        @NotNull
        Sex sex,

        @Schema(type = "string", pattern = "dd-MM-yyyy", example = "15-03-1995")
        @NotNull @Past @JsonFormat(pattern = ApiConstants.DATE_PATTERN)
        LocalDate birthDate,

        @Schema(example = "Software Engineer")
        @NotBlank @Size(max = JOB_TITLE_MAX_LENGTH)
        String jobTitle,

        @Schema(description = "Defaults to true when omitted", example = "true")
        Boolean active) {
}
