package com.claude.ai.repository;

import com.claude.ai.dto.EmployeeCompanyDTO;
import com.claude.ai.dto.EmployeeCreateRequest;
import com.claude.ai.mapper.EmployeeCompanyRowMapper;
import com.claude.ai.model.SalaryCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Slf4j
public class EmployeeRepositoryImpl implements EmployeeRepository {

    private final JdbcTemplate jdbcTemplate;
    private final EmployeeCompanyRowMapper rowMapper;

    private static final String BASE_SELECT_SQL =
            "SELECT e.id AS employee_id, e.name AS employee_name, e.email AS employee_email, " +
            "       e.designation AS employee_designation, e.salary AS employee_salary, " +
            "       c.id AS company_id, c.name AS company_name, c.industry AS company_industry, " +
            "       c.location AS company_location, c.founded_year AS company_founded_year, " +
            "       CASE WHEN e.salary > 100000 THEN 'HIGH' " +
            "            WHEN e.salary BETWEEN 50000 AND 100000 THEN 'MEDIUM' " +
            "            ELSE 'LOW' END AS salary_category " +
            "FROM employee e " +
            "JOIN company c ON e.company_id = c.id";

    @Override
    public List<EmployeeCompanyDTO> findAllWithCompanyAndSalaryCategory() {
        log.debug("Fetching all employees with company and salary category");
        return jdbcTemplate.query(BASE_SELECT_SQL, rowMapper);
    }

    @Override
    public Optional<EmployeeCompanyDTO> findByIdWithCompanyAndSalaryCategory(Long id) {
        log.debug("Fetching employee with id: {}", id);
        String sql = BASE_SELECT_SQL + " WHERE e.id = ?";
        List<EmployeeCompanyDTO> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<EmployeeCompanyDTO> findBySalaryCategory(SalaryCategory category) {
        log.debug("Fetching employees by salary category: {}", category);
        String whereClause = switch (category) {
            case HIGH -> " WHERE e.salary > 100000";
            case MEDIUM -> " WHERE e.salary BETWEEN 50000 AND 100000";
            case LOW -> " WHERE e.salary < 50000";
            default -> throw new IllegalArgumentException("Unknown salary category: " + category);
        };
        String sql = BASE_SELECT_SQL + whereClause;
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Long save(EmployeeCreateRequest request) {
        log.debug("Saving new employee with email: {}", request.getEmail());
        String sql = "INSERT INTO employee (name, email, designation, salary, company_id) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, request.getName());
            ps.setString(2, request.getEmail());
            ps.setString(3, request.getDesignation());
            ps.setBigDecimal(4, request.getSalary());
            ps.setLong(5, request.getCompanyId());
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey(), "Generated key was null after INSERT into employee").longValue();
    }

    @Override
    public int update(Long id, EmployeeCreateRequest request) {
        log.debug("Updating employee with id: {}", id);
        String sql = "UPDATE employee SET name = ?, email = ?, designation = ?, salary = ?, company_id = ? WHERE id = ?";
        return jdbcTemplate.update(sql,
                request.getName(),
                request.getEmail(),
                request.getDesignation(),
                request.getSalary(),
                request.getCompanyId(),
                id);
    }

    @Override
    public int deleteById(Long id) {
        log.debug("Deleting employee with id: {}", id);
        return jdbcTemplate.update("DELETE FROM employee WHERE id = ?", id);
    }
}
