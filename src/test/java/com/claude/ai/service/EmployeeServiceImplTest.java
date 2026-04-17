package com.claude.ai.service;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.exception.ResourceNotFoundException;
import com.claude.ai.model.SalaryCategory;
import com.claude.ai.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeServiceImpl;

    private EmployeeCompanyDTO buildDto(Long id) {
        return EmployeeCompanyDTO.builder()
                .employeeId(id)
                .employeeName("Test Employee")
                .employeeEmail("test" + id + "@example.com")
                .employeeDesignation("Developer")
                .employeeSalary(new BigDecimal("120000.00"))
                .companyId(1L)
                .companyName("TechCorp")
                .companyIndustry("Technology")
                .companyLocation("San Francisco")
                .companyFoundedYear(2005)
                .salaryCategory(SalaryCategory.HIGH)
                .build();
    }

    @Test
    void getAllEmployees_shouldReturnAllEmployees() {
        List<EmployeeCompanyDTO> expected = List.of(buildDto(1L), buildDto(2L));
        when(employeeRepository.findAllWithCompanyAndSalaryCategory()).thenReturn(expected);

        List<EmployeeCompanyDTO> result = employeeServiceImpl.getAllEmployees();

        assertThat(result).hasSize(2);
        verify(employeeRepository).findAllWithCompanyAndSalaryCategory();
    }

    @Test
    void getEmployeeById_shouldReturnEmployee_whenFound() {
        EmployeeCompanyDTO dto = buildDto(1L);
        when(employeeRepository.findByIdWithCompanyAndSalaryCategory(1L)).thenReturn(Optional.of(dto));

        EmployeeCompanyDTO result = employeeServiceImpl.getEmployeeById(1L);

        assertThat(result.getEmployeeId()).isEqualTo(1L);
        assertThat(result.getEmployeeName()).isEqualTo("Test Employee");
    }

    @Test
    void getEmployeeById_shouldThrowResourceNotFoundException_whenNotFound() {
        when(employeeRepository.findByIdWithCompanyAndSalaryCategory(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> employeeServiceImpl.getEmployeeById(99L));
    }

    @Test
    void createEmployee_shouldSaveAndReturnFullDTO() {
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .name("New Employee")
                .email("new@example.com")
                .designation("Developer")
                .salary(new BigDecimal("120000.00"))
                .companyId(1L)
                .build();
        EmployeeCompanyDTO dto = buildDto(1L);

        when(employeeRepository.save(request)).thenReturn(1L);
        when(employeeRepository.findByIdWithCompanyAndSalaryCategory(1L)).thenReturn(Optional.of(dto));

        EmployeeCompanyDTO result = employeeServiceImpl.createEmployee(request);

        assertThat(result.getEmployeeId()).isEqualTo(1L);
        verify(employeeRepository).save(request);
    }

    @Test
    void deleteEmployee_shouldThrowNotFound_whenEmployeeDoesNotExist() {
        when(employeeRepository.findByIdWithCompanyAndSalaryCategory(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> employeeServiceImpl.deleteEmployee(99L));
    }
}
