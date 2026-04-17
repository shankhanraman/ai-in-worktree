package com.claude.ai.controller;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.model.SalaryCategory;
import com.claude.ai.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Employee Management", description = "CRUD operations for employees with company info and salary classification")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "Get all employees", description = "Returns all employees with company details and salary category (HIGH/MEDIUM/LOW)")
    @ApiResponse(responseCode = "200", description = "List of employees retrieved successfully")
    @GetMapping
    public ResponseEntity<List<EmployeeCompanyDTO>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @Operation(summary = "Get employees by salary category", description = "Filter employees by salary category: HIGH (>100k), MEDIUM (50k-100k), LOW (<50k)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filtered list retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid salary category")
    })
    @GetMapping("/category/{category}")
    public ResponseEntity<List<EmployeeCompanyDTO>> getEmployeesByCategory(
            @Parameter(description = "Salary category filter", example = "HIGH")
            @PathVariable SalaryCategory category) {
        return ResponseEntity.ok(employeeService.getEmployeesByCategory(category));
    }

    @Operation(summary = "Get employee by ID", description = "Returns a single employee with company details and salary category")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee found"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeCompanyDTO> getEmployeeById(
            @Parameter(description = "Employee ID", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @Operation(summary = "Create a new employee", description = "Creates an employee and returns the full DTO with company info and computed salary category")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employee created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error in request body")
    })
    @PostMapping
    public ResponseEntity<EmployeeCompanyDTO> createEmployee(
            @RequestBody @Valid EmployeeCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(request));
    }

    @Operation(summary = "Update an existing employee", description = "Updates employee fields and returns the updated DTO with company info and recomputed salary category")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error in request body"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeCompanyDTO> updateEmployee(
            @Parameter(description = "Employee ID", example = "1")
            @PathVariable Long id,
            @RequestBody @Valid EmployeeCreateRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, request));
    }

    @Operation(summary = "Delete an employee", description = "Deletes an employee by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employee deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @Parameter(description = "Employee ID", example = "1")
            @PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
