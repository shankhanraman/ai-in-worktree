package com.claude.ai.mapper;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.model.SalaryCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EmployeeCompanyRowMapperTest {

    private final EmployeeCompanyRowMapper rowMapper = new EmployeeCompanyRowMapper();

    @Test
    void mapRow_shouldMapAllFields_correctly() throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("employee_id")).thenReturn(1L);
        when(rs.getString("employee_name")).thenReturn("Alice Smith");
        when(rs.getString("employee_email")).thenReturn("alice@example.com");
        when(rs.getString("employee_designation")).thenReturn("Engineer");
        when(rs.getBigDecimal("employee_salary")).thenReturn(new BigDecimal("150000.00"));
        when(rs.getLong("company_id")).thenReturn(10L);
        when(rs.getString("company_name")).thenReturn("TechCorp");
        when(rs.getString("company_industry")).thenReturn("Technology");
        when(rs.getString("company_location")).thenReturn("San Francisco");
        when(rs.getInt("company_founded_year")).thenReturn(2005);
        when(rs.getString("salary_category")).thenReturn("HIGH");

        EmployeeCompanyDTO result = rowMapper.mapRow(rs, 0);

        assertThat(result).isNotNull();
        assertThat(result.getEmployeeId()).isEqualTo(1L);
        assertThat(result.getEmployeeName()).isEqualTo("Alice Smith");
        assertThat(result.getEmployeeEmail()).isEqualTo("alice@example.com");
        assertThat(result.getEmployeeDesignation()).isEqualTo("Engineer");
        assertThat(result.getEmployeeSalary()).isEqualByComparingTo(new BigDecimal("150000.00"));
        assertThat(result.getCompanyId()).isEqualTo(10L);
        assertThat(result.getCompanyName()).isEqualTo("TechCorp");
        assertThat(result.getCompanyIndustry()).isEqualTo("Technology");
        assertThat(result.getCompanyLocation()).isEqualTo("San Francisco");
        assertThat(result.getCompanyFoundedYear()).isEqualTo(2005);
        assertThat(result.getSalaryCategory()).isEqualTo(SalaryCategory.HIGH);
    }

    @Test
    void mapRow_shouldHandleMediumSalaryCategory() throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("employee_id")).thenReturn(2L);
        when(rs.getString("employee_name")).thenReturn("Bob Jones");
        when(rs.getString("employee_email")).thenReturn("bob@example.com");
        when(rs.getString("employee_designation")).thenReturn("Analyst");
        when(rs.getBigDecimal("employee_salary")).thenReturn(new BigDecimal("75000.00"));
        when(rs.getLong("company_id")).thenReturn(2L);
        when(rs.getString("company_name")).thenReturn("FinanceHub");
        when(rs.getString("company_industry")).thenReturn("Finance");
        when(rs.getString("company_location")).thenReturn("New York");
        when(rs.getInt("company_founded_year")).thenReturn(1998);
        when(rs.getString("salary_category")).thenReturn("MEDIUM");

        EmployeeCompanyDTO result = rowMapper.mapRow(rs, 1);

        assertThat(result).isNotNull();
        assertThat(result.getSalaryCategory()).isEqualTo(SalaryCategory.MEDIUM);
    }

    @Test
    void mapRow_shouldHandleLowSalaryCategory() throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("employee_id")).thenReturn(3L);
        when(rs.getString("employee_name")).thenReturn("Carol White");
        when(rs.getString("employee_email")).thenReturn("carol@example.com");
        when(rs.getString("employee_designation")).thenReturn("Intern");
        when(rs.getBigDecimal("employee_salary")).thenReturn(new BigDecimal("30000.00"));
        when(rs.getLong("company_id")).thenReturn(4L);
        when(rs.getString("company_name")).thenReturn("EduWorld");
        when(rs.getString("company_industry")).thenReturn("Education");
        when(rs.getString("company_location")).thenReturn("Chicago");
        when(rs.getInt("company_founded_year")).thenReturn(2015);
        when(rs.getString("salary_category")).thenReturn("LOW");

        EmployeeCompanyDTO result = rowMapper.mapRow(rs, 2);

        assertThat(result).isNotNull();
        assertThat(result.getSalaryCategory()).isEqualTo(SalaryCategory.LOW);
    }
}
