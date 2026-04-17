package com.claude.ai.mapper;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.model.SalaryCategory;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class EmployeeCompanyRowMapper implements RowMapper<EmployeeCompanyDTO> {

    @Override
    public EmployeeCompanyDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
        String categoryStr = rs.getString("salary_category");
        SalaryCategory salaryCategory;
        try {
            salaryCategory = SalaryCategory.valueOf(categoryStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Unknown salary_category value '%s' for employee_id %d".formatted(categoryStr, rs.getLong("employee_id")), e);
        }

        return EmployeeCompanyDTO.builder()
                .employeeId(rs.getLong("employee_id"))
                .employeeName(rs.getString("employee_name"))
                .employeeEmail(rs.getString("employee_email"))
                .employeeDesignation(rs.getString("employee_designation"))
                .employeeSalary(rs.getBigDecimal("employee_salary"))
                .companyId(rs.getLong("company_id"))
                .companyName(rs.getString("company_name"))
                .companyIndustry(rs.getString("company_industry"))
                .companyLocation(rs.getString("company_location"))
                .companyFoundedYear(rs.getInt("company_founded_year"))
                .salaryCategory(salaryCategory)
                .build();
    }
}
