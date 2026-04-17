package com.claude.ai.service;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.model.SalaryCategory;

import java.util.List;

public interface EmployeeService {

    List<EmployeeCompanyDTO> getAllEmployees();

    EmployeeCompanyDTO getEmployeeById(Long id);

    List<EmployeeCompanyDTO> getEmployeesByCategory(SalaryCategory category);

    EmployeeCompanyDTO createEmployee(EmployeeCreateRequest request);

    EmployeeCompanyDTO updateEmployee(Long id, EmployeeCreateRequest request);

    void deleteEmployee(Long id);
}
