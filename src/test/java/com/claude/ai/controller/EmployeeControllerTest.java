package com.claude.ai.controller;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.exception.ResourceNotFoundException;
import com.claude.ai.model.SalaryCategory;
import com.claude.ai.service.EmployeeService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.cache.autoconfigure.CacheAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@ImportAutoConfiguration(CacheAutoConfiguration.class)
@TestPropertySource(properties = "spring.cache.type=none")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService employeeService;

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
    void getAllEmployees_returns200WithList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(buildDto(1L), buildDto(2L)));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getEmployeeById_returns200_whenFound() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(buildDto(1L));

        mockMvc.perform(get("/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(1));
    }

    @Test
    void getEmployeeById_returns404_whenNotFound() throws Exception {
        when(employeeService.getEmployeeById(99L))
                .thenThrow(new ResourceNotFoundException("Employee not found with id: 99"));

        mockMvc.perform(get("/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getEmployeesByCategory_returns200() throws Exception {
        when(employeeService.getEmployeesByCategory(SalaryCategory.HIGH))
                .thenReturn(List.of(buildDto(1L)));

        mockMvc.perform(get("/employees/category/HIGH"))
                .andExpect(status().isOk());
    }

    @Test
    void createEmployee_returns201_withValidBody() throws Exception {
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .name("New Employee")
                .email("new@example.com")
                .designation("Developer")
                .salary(new BigDecimal("120000.00"))
                .companyId(1L)
                .build();
        when(employeeService.createEmployee(any(EmployeeCreateRequest.class))).thenReturn(buildDto(1L));

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void createEmployee_returns400_withInvalidBody() throws Exception {
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .name("")
                .email("not-an-email")
                .designation("")
                .salary(null)
                .companyId(null)
                .build();

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateEmployee_returns200() throws Exception {
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .name("Updated Employee")
                .email("updated@example.com")
                .designation("Senior Developer")
                .salary(new BigDecimal("130000.00"))
                .companyId(1L)
                .build();
        when(employeeService.updateEmployee(eq(1L), any(EmployeeCreateRequest.class)))
                .thenReturn(buildDto(1L));

        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteEmployee_returns204() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());
    }
}
