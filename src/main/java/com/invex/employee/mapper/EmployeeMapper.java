package com.invex.employee.mapper;

import com.invex.employee.domain.Employee;
import com.invex.employee.dto.EmployeeRequest;
import com.invex.employee.dto.EmployeeResponse;
import com.invex.employee.dto.EmployeeUpdateRequest;
import java.util.Optional;
import java.util.function.Consumer;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest request) {
        return Employee.builder()
                .firstName(normalize(request.firstName()))
                .middleName(normalize(request.middleName()))
                .paternalSurname(normalize(request.paternalSurname()))
                .maternalSurname(normalize(request.maternalSurname()))
                .age(request.age())
                .sex(request.sex())
                .birthDate(request.birthDate())
                .jobTitle(normalize(request.jobTitle()))
                .active(Optional.ofNullable(request.active()).orElse(Boolean.TRUE))
                .build();
    }

    public EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .middleName(employee.getMiddleName())
                .paternalSurname(employee.getPaternalSurname())
                .maternalSurname(employee.getMaternalSurname())
                .age(employee.getAge())
                .sex(employee.getSex())
                .birthDate(employee.getBirthDate())
                .jobTitle(employee.getJobTitle())
                .createdAt(employee.getCreatedAt())
                .active(employee.getActive())
                .build();
    }

    public void applyUpdate(Employee employee, EmployeeUpdateRequest request) {
        setIfPresent(normalize(request.firstName()), employee::setFirstName);
        setIfPresent(normalize(request.middleName()), employee::setMiddleName);
        setIfPresent(normalize(request.paternalSurname()), employee::setPaternalSurname);
        setIfPresent(normalize(request.maternalSurname()), employee::setMaternalSurname);
        setIfPresent(request.age(), employee::setAge);
        setIfPresent(request.sex(), employee::setSex);
        setIfPresent(request.birthDate(), employee::setBirthDate);
        setIfPresent(normalize(request.jobTitle()), employee::setJobTitle);
        setIfPresent(request.active(), employee::setActive);
    }

    private static <T> void setIfPresent(T value, Consumer<T> setter) {
        Optional.ofNullable(value).ifPresent(setter);
    }

    private static String normalize(String value) {
        return Optional.ofNullable(value)
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(text -> text.replaceAll("\\s+", " "))
                .orElse(null);
    }
}
