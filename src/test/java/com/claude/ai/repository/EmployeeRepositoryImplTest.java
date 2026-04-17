package com.claude.ai.repository;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.model.SalaryCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class EmployeeRepositoryImplTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void findAllWithCompanyAndSalaryCategory_returnsNonEmptyList() {
        List<EmployeeCompanyDTO> result = employeeRepository.findAllWithCompanyAndSalaryCategory();
        assertThat(result).isNotEmpty();
    }

    @Test
    void findByIdWithCompanyAndSalaryCategory_returnsEmployee_whenExists() {
        Optional<EmployeeCompanyDTO> result = employeeRepository.findByIdWithCompanyAndSalaryCategory(1L);
        assertThat(result).isPresent();
        assertThat(result.get().getEmployeeId()).isEqualTo(1L);
    }

    @Test
    void findBySalaryCategory_HIGH_returnsOnlyHighSalaryEmployees() {
        List<EmployeeCompanyDTO> result = employeeRepository.findBySalaryCategory(SalaryCategory.HIGH);
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(dto ->
                assertThat(dto.getEmployeeSalary()).isGreaterThan(new BigDecimal("100000")));
    }

    @Test
    void save_andFindById_roundTrip() {
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .name("Integration Test Employee")
                .email("integration.test.unique@example.com")
                .designation("QA Engineer")
                .salary(new BigDecimal("85000.00"))
                .companyId(1L)
                .build();

        Long savedId = employeeRepository.save(request);
        assertThat(savedId).isNotNull().isPositive();

        Optional<EmployeeCompanyDTO> found = employeeRepository.findByIdWithCompanyAndSalaryCategory(savedId);
        assertThat(found).isPresent();
        assertThat(found.get().getEmployeeName()).isEqualTo("Integration Test Employee");
        assertThat(found.get().getEmployeeEmail()).isEqualTo("integration.test.unique@example.com");
        assertThat(found.get().getEmployeeSalary()).isEqualByComparingTo(new BigDecimal("85000.00"));
        assertThat(found.get().getSalaryCategory()).isEqualTo(SalaryCategory.MEDIUM);
    }

    @Test
    void deleteById_removesEmployee() {
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .name("Employee To Delete")
                .email("delete.me.unique@example.com")
                .designation("Temporary")
                .salary(new BigDecimal("40000.00"))
                .companyId(1L)
                .build();

        Long savedId = employeeRepository.save(request);
        assertThat(savedId).isNotNull();

        int rowsDeleted = employeeRepository.deleteById(savedId);
        assertThat(rowsDeleted).isEqualTo(1);

        Optional<EmployeeCompanyDTO> found = employeeRepository.findByIdWithCompanyAndSalaryCategory(savedId);
        assertThat(found).isEmpty();
    }
}
