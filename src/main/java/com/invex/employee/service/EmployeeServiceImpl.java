package com.invex.employee.service;

import com.invex.employee.domain.Employee;
import com.invex.employee.dto.EmployeeRequest;
import com.invex.employee.dto.EmployeeResponse;
import com.invex.employee.dto.EmployeeUpdateRequest;
import com.invex.employee.exception.EmployeeNotFoundException;
import com.invex.employee.mapper.EmployeeMapper;
import com.invex.employee.repository.EmployeeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.ASC, "id");

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;
    private final EmployeeRulesValidator rulesValidator;

    @Override
    public List<EmployeeResponse> findAll() {
        return repository.findAll(DEFAULT_SORT).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public EmployeeResponse findById(Long id) {
        return mapper.toResponse(getExisting(id));
    }

    @Override
    @Transactional
    public List<EmployeeResponse> createAll(List<EmployeeRequest> requests) {
        List<Employee> employees = requests.stream()
                .map(mapper::toEntity)
                .toList();
        employees.forEach(rulesValidator::validate);

        List<EmployeeResponse> created = repository.saveAll(employees).stream()
                .map(mapper::toResponse)
                .toList();
        log.info("Created {} employee(s)", created.size());
        return created;
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = getExisting(id);
        mapper.applyUpdate(employee, request);
        rulesValidator.validate(employee);

        Employee saved = repository.save(employee);
        log.info("Updated employee id={}", id);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(getExisting(id));
        log.info("Deleted employee id={}", id);
    }

    @Override
    public List<EmployeeResponse> searchByName(String name) {
        return repository.searchByName(name.trim()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private Employee getExisting(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
