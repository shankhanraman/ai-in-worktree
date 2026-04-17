package com.claude.ai.repository;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.model.SalaryCategory;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {

    List<EmployeeCompanyDTO> findAllWithCompanyAndSalaryCategory();

    Optional<EmployeeCompanyDTO> findByIdWithCompanyAndSalaryCategory(Long id);

    List<EmployeeCompanyDTO> findBySalaryCategory(SalaryCategory category);

    Long save(EmployeeCreateRequest request);

    int update(Long id, EmployeeCreateRequest request);

    int deleteById(Long id);
}
