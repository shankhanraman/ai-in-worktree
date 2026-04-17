package com.claude.ai.dto;

import com.claude.ai.model.SalaryCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Employee with company details and computed salary category")
public class EmployeeCompanyDTO {

    @Schema(description = "Employee ID", example = "1")
    private Long employeeId;

    @Schema(description = "Employee name", example = "John Smith")
    private String employeeName;

    @Schema(description = "Employee email", example = "john.smith@techcorp.com")
    private String employeeEmail;

    @Schema(description = "Job designation", example = "Senior Developer")
    private String employeeDesignation;

    @Schema(description = "Employee salary", example = "120000.00")
    private BigDecimal employeeSalary;

    @Schema(description = "Company ID", example = "1")
    private Long companyId;

    @Schema(description = "Company name", example = "TechCorp")
    private String companyName;

    @Schema(description = "Company industry", example = "Technology")
    private String companyIndustry;

    @Schema(description = "Company location", example = "San Francisco")
    private String companyLocation;

    @Schema(description = "Year company was founded", example = "2005")
    private Integer companyFoundedYear;

    @Schema(description = "Salary category: HIGH (>100k), MEDIUM (50k-100k), LOW (<50k)", example = "HIGH")
    private SalaryCategory salaryCategory;
}
