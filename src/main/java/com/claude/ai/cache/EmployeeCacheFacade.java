package com.claude.ai.cache;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.model.SalaryCategory;
import com.claude.ai.service.EmployeeService;
import com.claude.ai.service.EmployeeServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Primary
@Slf4j
public class EmployeeCacheFacade implements EmployeeService {

    private final EmployeeService employeeService;

    public EmployeeCacheFacade(@Qualifier("employeeServiceImpl") EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    @Cacheable("employees")
    public List<EmployeeCompanyDTO> getAllEmployees() {
        log.debug("Cache miss for getAllEmployees, fetching from service");
        return employeeService.getAllEmployees();
    }

    @Override
    @Cacheable(value = "employees", key = "#id")
    public EmployeeCompanyDTO getEmployeeById(Long id) {
        log.debug("Cache miss for getEmployeeById id={}, fetching from service", id);
        return employeeService.getEmployeeById(id);
    }

    @Override
    @Cacheable(value = "employeesByCategory", key = "#category")
    public List<EmployeeCompanyDTO> getEmployeesByCategory(SalaryCategory category) {
        log.debug("Cache miss for getEmployeesByCategory category={}, fetching from service", category);
        return employeeService.getEmployeesByCategory(category);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "employees", allEntries = true),
            @CacheEvict(value = "employeesByCategory", allEntries = true)
    })
    public EmployeeCompanyDTO createEmployee(EmployeeCreateRequest request) {
        log.debug("Creating employee, evicting all employee caches");
        return employeeService.createEmployee(request);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "employees", allEntries = true),
            @CacheEvict(value = "employeesByCategory", allEntries = true)
    })
    public EmployeeCompanyDTO updateEmployee(Long id, EmployeeCreateRequest request) {
        log.debug("Updating employee id={}, evicting caches", id);
        return employeeService.updateEmployee(id, request);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "employees", allEntries = true),
            @CacheEvict(value = "employeesByCategory", allEntries = true)
    })
    public void deleteEmployee(Long id) {
        log.debug("Deleting employee id={}, evicting all employee caches", id);
        employeeService.deleteEmployee(id);
    }
}
