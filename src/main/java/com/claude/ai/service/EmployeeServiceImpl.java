package com.claude.ai.service;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.exception.ResourceNotFoundException;
import com.claude.ai.model.SalaryCategory;
import com.claude.ai.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeCompanyDTO> getAllEmployees() {
        List<EmployeeCompanyDTO> employees = employeeRepository.findAllWithCompanyAndSalaryCategory();
        log.debug("Found {} employees", employees.size());
        return employees;
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeCompanyDTO getEmployeeById(Long id) {
        return employeeRepository.findByIdWithCompanyAndSalaryCategory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeCompanyDTO> getEmployeesByCategory(SalaryCategory category) {
        return employeeRepository.findBySalaryCategory(category);
    }

    @Override
    @Transactional
    public EmployeeCompanyDTO createEmployee(EmployeeCreateRequest request) {
        Long id = employeeRepository.save(request);
        return getEmployeeById(id);
    }

    @Override
    @Transactional
    public EmployeeCompanyDTO updateEmployee(Long id, EmployeeCreateRequest request) {
        getEmployeeById(id);
        employeeRepository.update(id, request);
        return getEmployeeById(id);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        getEmployeeById(id);
        employeeRepository.deleteById(id);
    }
}
