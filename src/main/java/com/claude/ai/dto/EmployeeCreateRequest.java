package com.claude.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body for creating or updating an employee")
public class EmployeeCreateRequest {

    @NotBlank
    @Schema(description = "Employee name", example = "John Smith")
    private String name;

    @NotBlank
    @Email
    @Schema(description = "Employee email address", example = "john.smith@techcorp.com")
    private String email;

    @NotBlank
    @Schema(description = "Job designation", example = "Senior Developer")
    private String designation;

    @NotNull
    @DecimalMin("0.01")
    @Schema(description = "Employee salary", example = "120000.00")
    private BigDecimal salary;

    @NotNull
    @Schema(description = "Company ID the employee belongs to", example = "1")
    private Long companyId;
}
