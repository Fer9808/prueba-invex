package com.invex.employee.dto;

import static com.invex.employee.constants.ValidationConstants.AT_LEAST_ONE_FIELD_MESSAGE;
import static com.invex.employee.constants.ValidationConstants.JOB_TITLE_MAX_LENGTH;
import static com.invex.employee.constants.ValidationConstants.MAX_AGE;
import static com.invex.employee.constants.ValidationConstants.MIN_AGE;
import static com.invex.employee.constants.ValidationConstants.NAME_MAX_LENGTH;
import static com.invex.employee.constants.ValidationConstants.NAME_PATTERN_MESSAGE;
import static com.invex.employee.constants.ValidationConstants.NAME_REGEX;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invex.employee.constants.ApiConstants;
import com.invex.employee.domain.Sex;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.Objects;
import java.util.stream.Stream;
import javax.validation.constraints.AssertFalse;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.Builder;

@Builder
@Schema(description = "Fields to update; omitted fields keep their current value")
public record EmployeeUpdateRequest(

        @Schema(example = "Juan")
        @Size(min = 1, max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String firstName,

        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String middleName,

        @Size(min = 1, max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String paternalSurname,

        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_PATTERN_MESSAGE)
        String maternalSurname,

        @Min(MIN_AGE) @Max(MAX_AGE)
        Integer age,

        Sex sex,

        @Schema(type = "string", pattern = "dd-MM-yyyy", example = "15-03-1995")
        @Past @JsonFormat(pattern = ApiConstants.DATE_PATTERN)
        LocalDate birthDate,

        @Schema(example = "Tech Lead")
        @Size(min = 1, max = JOB_TITLE_MAX_LENGTH)
        String jobTitle,

        @Schema(example = "false")
        Boolean active) {

    @JsonIgnore
    @Schema(hidden = true)
    @AssertFalse(message = AT_LEAST_ONE_FIELD_MESSAGE)
    public boolean isEmpty() {
        return Stream.of(firstName, middleName, paternalSurname, maternalSurname, age, sex, birthDate, jobTitle, active)
                .allMatch(Objects::isNull);
    }
}
