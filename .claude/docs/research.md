# Research: Person Management Feature (Employee-Company with Salary Classification)

## 1. Orientation

### Language & Build System
- **Java 21** with **Spring Boot 4.0.5**
- **Gradle 9.4.1** with Kotlin DSL (`build.gradle.kts`)
- Project name: `ai` (defined in `settings.gradle.kts`)
- Group: `com.claude`, version: `0.0.1-SNAPSHOT`

### Entry Point
- `src/main/java/com/claude/ai/AiApplication.java` -- standard `@SpringBootApplication` with `SpringApplication.run()`

### Current Project State
This is a freshly initialized Spring Boot project from Spring Initializr. It contains:
- `AiApplication.java` -- entry point (no custom code)
- `AiApplicationTests.java` -- single `contextLoads()` test
- `application.properties` -- only `spring.application.name=ai`
- No existing controllers, services, repositories, entities, DTOs, or SQL files
- No existing sub-packages under `com.claude.ai`

### Existing Dependencies (from `build.gradle.kts`)
| Dependency | Scope | Notes |
|---|---|---|
| `spring-boot-starter-session-jdbc` | implementation | Provides session management AND pulls in `spring-boot-starter-jdbc` transitively |
| `spring-boot-starter-webmvc` | implementation | REST controllers, Spring MVC |
| `lombok` | compileOnly + annotationProcessor | Boilerplate reduction |
| `postgresql` | runtimeOnly | PostgreSQL JDBC driver |
| `spring-boot-starter-session-jdbc-test` | testImplementation | Test support for session JDBC |
| `spring-boot-starter-webmvc-test` | testImplementation | MockMvc test support |
| `junit-platform-launcher` | testRuntimeOnly | JUnit 5 platform |

### Test Framework
- JUnit 5 via `useJUnitPlatform()` in Gradle config
- MockMvc available through `spring-boot-starter-webmvc-test`

---

## 2. Relevant Code Map

### Existing Files (All Paths Absolute)

| File | Description |
|---|---|
| `C:\demo\claude\src\person-mgmt-feature\build.gradle.kts` | Build configuration with dependencies |
| `C:\demo\claude\src\person-mgmt-feature\settings.gradle.kts` | Project name = "ai" |
| `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\AiApplication.java` | Spring Boot entry point |
| `C:\demo\claude\src\person-mgmt-feature\src\main\resources\application.properties` | Only has `spring.application.name=ai` |
| `C:\demo\claude\src\person-mgmt-feature\src\test\java\com\claude\ai\AiApplicationTests.java` | Context load test |
| `C:\demo\claude\src\person-mgmt-feature\CLAUDE.md` | Project conventions and rules |

### Files to Create

#### SQL Files
| File | Description |
|---|---|
| `src/main/resources/schema.sql` | DDL for `company` and `employee` tables |
| `src/main/resources/data.sql` | INSERT statements for 5+ companies and 15+ employees |

#### Java Source Files (under `src/main/java/com/claude/ai/`)
| File | Package | Description |
|---|---|---|
| `model/SalaryCategory.java` | `com.claude.ai.model` | Enum: HIGH, MEDIUM, LOW |
| `dto/EmployeeCompanyDTO.java` | `com.claude.ai.dto` | DTO with all joined fields + SalaryCategory |
| `dto/EmployeeCreateRequest.java` | `com.claude.ai.dto` | Request body for POST/PUT |
| `mapper/EmployeeCompanyRowMapper.java` | `com.claude.ai.mapper` | RowMapper for ResultSet -> EmployeeCompanyDTO |
| `repository/EmployeeRepository.java` | `com.claude.ai.repository` | Interface for employee data access |
| `repository/EmployeeRepositoryImpl.java` | `com.claude.ai.repository` | JdbcTemplate implementation |
| `service/EmployeeService.java` | `com.claude.ai.service` | Service interface |
| `service/EmployeeServiceImpl.java` | `com.claude.ai.service` | Service implementation |
| `controller/EmployeeController.java` | `com.claude.ai.controller` | REST controller with 6 endpoints |
| `exception/ResourceNotFoundException.java` | `com.claude.ai.exception` | Custom 404 exception |
| `exception/GlobalExceptionHandler.java` | `com.claude.ai.exception` | @RestControllerAdvice for error handling |

#### Java Test Files (under `src/test/java/com/claude/ai/`)
| File | Description |
|---|---|
| `controller/EmployeeControllerTest.java` | MockMvc tests for the REST controller |
| `service/EmployeeServiceImplTest.java` | Unit tests for the service layer |
| `repository/EmployeeRepositoryImplTest.java` | Tests for JdbcTemplate repository |
| `mapper/EmployeeCompanyRowMapperTest.java` | Unit test for RowMapper |

---

## 3. Constraints & Risks

### 3.1 Dependency Analysis

**`spring-boot-starter-jdbc` is already available transitively.** The `spring-boot-starter-session-jdbc` dependency pulls in `spring-boot-starter-jdbc`, which provides:
- `JdbcTemplate` and `NamedParameterJdbcTemplate`
- DataSource auto-configuration
- Transaction management via `DataSourceTransactionManager`

This means **no new dependencies need to be added to `build.gradle.kts`** for the core feature. The PostgreSQL driver is already present as `runtimeOnly`.

However, the following should be verified/considered:
- **spring-boot-starter-validation**: Not currently listed. If request body validation (`@Valid`, `@NotBlank`, etc.) is needed on the create/update endpoints, this dependency must be added. Spring Boot 4.x does NOT include validation by default -- it must be explicitly declared.

**Recommendation**: Add `implementation("org.springframework.boot:spring-boot-starter-validation")` to `build.gradle.kts`.

### 3.2 Application Properties

`application.properties` currently has only `spring.application.name=ai`. The following must be added:
- `spring.datasource.url` -- PostgreSQL JDBC URL
- `spring.datasource.username` -- DB username
- `spring.datasource.password` -- DB password
- `spring.sql.init.mode=always` -- to execute `schema.sql` and `data.sql` on startup
- `spring.sql.init.platform=postgresql` -- (optional, for platform-specific scripts)

Per CLAUDE.md: secrets should be externalized. The datasource config can use environment variable placeholders:
```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/person_mgmt}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

### 3.3 JdbcTemplate vs JPA

The requirement explicitly states **JdbcTemplate (NOT JPA)**. This means:
- No `@Entity` annotations
- No Spring Data JPA repositories (`JpaRepository`)
- No Hibernate ORM
- Manual SQL queries via `JdbcTemplate`
- Manual `RowMapper` implementations
- The `spring-boot-starter-data-jpa` dependency is NOT needed and should NOT be added

The `spring-boot-starter-session-jdbc` already provides the JDBC infrastructure needed.

### 3.4 SQL Initialization

Spring Boot supports `schema.sql` and `data.sql` in `src/main/resources/`. With `spring.sql.init.mode=always`:
- `schema.sql` runs first (DDL)
- `data.sql` runs second (DML)

Risk: On repeated startups, `schema.sql` will fail if tables already exist. Use `CREATE TABLE IF NOT EXISTS` or `DROP TABLE IF EXISTS` to handle idempotency. For `data.sql`, consider using `INSERT ... ON CONFLICT DO NOTHING` (PostgreSQL-specific) or truncating before inserting.

### 3.5 Convention Constraints (from CLAUDE.md)

| Constraint | Impact |
|---|---|
| Controllers return `ResponseEntity<T>` | All controller methods must wrap responses |
| Inject service interface (not impl) | Controller injects `EmployeeService`, not `EmployeeServiceImpl` |
| Zero business logic in controllers | All logic in service layer |
| `@Transactional` only on service methods | Repository and controller are not transactional |
| Read-only methods: `@Transactional(readOnly = true)` | GET endpoints' service methods |
| Money/salary fields: `BigDecimal` | Salary column in DB and DTO must use `BigDecimal` |
| Enum columns: `@Enumerated(EnumType.STRING)` | Not applicable since we use JdbcTemplate, not JPA. The enum mapping is handled in the RowMapper. |
| `@Cacheable`/`@CacheEvict`/`@CachePut` only on CacheFacade classes | If caching is added, a separate `EmployeeCacheFacade` is needed |
| No `System.out.println` -- use `@Slf4j` | All logging via Lombok's `@Slf4j` |
| No field-level `@Autowired` | Constructor injection via `@RequiredArgsConstructor` |

### 3.6 Caching Question

The requirement explicitly states: **"The user wants to be asked whether caching should be added before service implementation."** This is an open decision point that should be flagged in the plan. If caching is added:
- A `CacheFacade` class is required per CLAUDE.md conventions
- `spring-boot-starter-cache` dependency would be needed
- Cache configuration would go in `application.properties`

### 3.7 Session JDBC Concern

The project includes `spring-boot-starter-session-jdbc` which expects a `SPRING_SESSION` table. If session management is not actually needed for this feature, this dependency may cause startup issues if the session table schema is not present. This is pre-existing and outside the scope of this feature, but should be noted.

### 3.8 Test Database

CLAUDE.md says **PostgreSQL only -- no H2 or embedded DBs**. For tests:
- Integration tests should use **Testcontainers** with PostgreSQL
- Unit tests can mock `JdbcTemplate` directly
- The existing `AiApplicationTests.java` with `@SpringBootTest` will require a running PostgreSQL (or Testcontainers) to pass

Risk: If Testcontainers is used, `org.testcontainers:postgresql` and `org.testcontainers:junit-jupiter` dependencies must be added to `build.gradle.kts` under `testImplementation`.

---

## 4. Key Observations

### 4.1 The JOIN + CASE WHEN Query

The central query for this feature is:

```sql
SELECT
    e.id AS employee_id,
    e.name AS employee_name,
    e.email AS employee_email,
    e.designation AS employee_designation,
    e.salary AS employee_salary,
    c.id AS company_id,
    c.name AS company_name,
    c.industry AS company_industry,
    c.location AS company_location,
    c.founded_year AS company_founded_year,
    CASE
        WHEN e.salary > 100000 THEN 'HIGH'
        WHEN e.salary BETWEEN 50000 AND 100000 THEN 'MEDIUM'
        ELSE 'LOW'
    END AS salary_category
FROM employee e
JOIN company c ON e.company_id = c.id
```

For filtering by category, a WHERE clause wrapping the CASE or using the same conditions:

```sql
WHERE e.salary > 100000          -- for HIGH
WHERE e.salary BETWEEN 50000 AND 100000  -- for MEDIUM
WHERE e.salary < 50000           -- for LOW
```

Alternatively, use a subquery or CTE with the CASE and filter on the alias. The simplest approach is to translate the enum to salary range conditions directly.

### 4.2 Schema Design

```sql
CREATE TABLE IF NOT EXISTS company (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    industry VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL,
    founded_year INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS employee (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    designation VARCHAR(255) NOT NULL,
    salary DECIMAL(15, 2) NOT NULL,
    company_id BIGINT NOT NULL,
    CONSTRAINT fk_employee_company FOREIGN KEY (company_id) REFERENCES company(id)
);
```

Key decisions:
- `BIGSERIAL` for auto-increment IDs (PostgreSQL idiom)
- `DECIMAL(15, 2)` for salary (maps to `BigDecimal` in Java)
- `UNIQUE` constraint on employee email
- Foreign key from `employee.company_id` to `company.id`

### 4.3 DTO Design

`EmployeeCompanyDTO` should contain all fields from both tables plus the computed salary category:

```
- Long employeeId
- String employeeName
- String employeeEmail
- String employeeDesignation
- BigDecimal employeeSalary
- Long companyId
- String companyName
- String companyIndustry
- String companyLocation
- Integer companyFoundedYear
- SalaryCategory salaryCategory
```

Since this is a read-only projection DTO, it can be a Lombok `@Data` / `@Builder` class or a Java record. Given the CLAUDE.md convention to use Lombok (`@Data`, `@Builder`), a Lombok-annotated class is appropriate.

`EmployeeCreateRequest` for POST/PUT:

```
- String name
- String email
- String designation
- BigDecimal salary
- Long companyId
```

### 4.4 RowMapper Design

The `EmployeeCompanyRowMapper` implements `RowMapper<EmployeeCompanyDTO>`:
- Maps all columns from the JOIN query ResultSet
- Converts the `salary_category` string column to `SalaryCategory.valueOf(rs.getString("salary_category"))`

### 4.5 Repository Design (JdbcTemplate)

The repository interface defines:
- `List<EmployeeCompanyDTO> findAllWithCompanyAndSalaryCategory()` -- the main JOIN + CASE query
- `EmployeeCompanyDTO findByIdWithCompanyAndSalaryCategory(Long id)` -- single employee
- `List<EmployeeCompanyDTO> findBySalaryCategory(SalaryCategory category)` -- filtered by category
- `int save(EmployeeCreateRequest request)` -- INSERT
- `int update(Long id, EmployeeCreateRequest request)` -- UPDATE
- `int deleteById(Long id)` -- DELETE

The implementation class uses `JdbcTemplate` (or `NamedParameterJdbcTemplate`) and the `EmployeeCompanyRowMapper`.

For the category filter, the implementation should translate `SalaryCategory` to WHERE conditions on `e.salary`:
- `HIGH` -> `e.salary > 100000`
- `MEDIUM` -> `e.salary BETWEEN 50000 AND 100000`
- `LOW` -> `e.salary < 50000`

### 4.6 Service Layer Design

Interface:
```
EmployeeService {
    List<EmployeeCompanyDTO> getAllEmployees();
    EmployeeCompanyDTO getEmployeeById(Long id);
    List<EmployeeCompanyDTO> getEmployeesByCategory(SalaryCategory category);
    EmployeeCompanyDTO createEmployee(EmployeeCreateRequest request);
    EmployeeCompanyDTO updateEmployee(Long id, EmployeeCreateRequest request);
    void deleteEmployee(Long id);
}
```

Implementation:
- `@Service` annotation
- `@RequiredArgsConstructor` for constructor injection of the repository
- `@Transactional(readOnly = true)` on read methods
- `@Transactional` on write methods
- Throws `ResourceNotFoundException` when employee not found

### 4.7 API Documentation (Swagger/OpenAPI)

The project uses **SpringDoc OpenAPI** (`springdoc-openapi-starter-webmvc-ui`) for auto-generated API documentation:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/api-docs`
- Controller endpoints annotated with `@Operation`, `@ApiResponse`, `@Tag`
- DTOs annotated with `@Schema` for field descriptions and examples
- Configuration in `com.claude.ai.config.OpenApiConfig`

### 4.8 Controller Design

```
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;

    GET  /employees                       -> getAllEmployees()
    GET  /employees/{id}                  -> getEmployeeById(Long id)
    GET  /employees/category/{category}   -> getEmployeesByCategory(SalaryCategory category)
    POST /employees                       -> createEmployee(EmployeeCreateRequest request)
    PUT  /employees/{id}                  -> updateEmployee(Long id, EmployeeCreateRequest request)
    DELETE /employees/{id}                -> deleteEmployee(Long id)
}
```

All methods return `ResponseEntity<T>`. No business logic in the controller.

### 4.8 Sample Data Specification

5 companies spanning different industries:

| Company | Industry | Location | Founded |
|---|---|---|---|
| TechCorp | Technology | San Francisco | 2005 |
| FinanceHub | Finance | New York | 1998 |
| HealthPlus | Healthcare | Boston | 2010 |
| EduWorld | Education | Chicago | 2015 |
| GreenEnergy | Energy | Austin | 2012 |

15+ employees distributed across salary ranges:
- **HIGH** (>100000): ~5 employees
- **MEDIUM** (50000-100000): ~5 employees
- **LOW** (<50000): ~5 employees

Distributed across all 5 companies to make the JOIN meaningful.

### 4.9 BETWEEN Boundary Consideration

The salary classification has a potential boundary issue:
- HIGH: salary > 100000
- MEDIUM: salary BETWEEN 50000 AND 100000 (SQL BETWEEN is inclusive on both ends)
- LOW: salary < 50000

A salary of exactly 50000 falls into MEDIUM (via BETWEEN). A salary of exactly 100000 also falls into MEDIUM. This is consistent and gap-free.

---

## 5. Recommendations

### 5.1 Dependencies to Add

Add to `build.gradle.kts`:
```kotlin
implementation("org.springframework.boot:spring-boot-starter-validation")
implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")
```

Optionally for testing with Testcontainers:
```kotlin
testImplementation("org.testcontainers:postgresql")
testImplementation("org.testcontainers:junit-jupiter")
```

### 5.2 Application Properties to Add

```properties
# Datasource
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/person_mgmt}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}

# SQL initialization
spring.sql.init.mode=always
```

### 5.3 Package Structure

```
com.claude.ai/
  AiApplication.java              (exists)
  config/
    OpenApiConfig.java             (Swagger/OpenAPI configuration)
  controller/
    EmployeeController.java
  service/
    EmployeeService.java           (interface)
    EmployeeServiceImpl.java
  repository/
    EmployeeRepository.java        (interface)
    EmployeeRepositoryImpl.java
  dto/
    EmployeeCompanyDTO.java
    EmployeeCreateRequest.java
  model/
    SalaryCategory.java            (enum)
  mapper/
    EmployeeCompanyRowMapper.java
  exception/
    ResourceNotFoundException.java
    GlobalExceptionHandler.java
```

### 5.4 Implementation Order

1. `schema.sql` and `data.sql` -- foundation
2. `SalaryCategory` enum -- no dependencies
3. `EmployeeCompanyDTO` and `EmployeeCreateRequest` -- no dependencies
4. `EmployeeCompanyRowMapper` -- depends on DTO + enum
5. `EmployeeRepository` interface -- depends on DTO + enum
6. `EmployeeRepositoryImpl` -- depends on repository interface + RowMapper + JdbcTemplate
7. `ResourceNotFoundException` and `GlobalExceptionHandler` -- standalone
8. `EmployeeService` interface -- depends on DTO + enum
9. **ASK USER ABOUT CACHING** -- decision point before service impl
10. `EmployeeServiceImpl` -- depends on service interface + repository
11. `EmployeeController` -- depends on service interface + DTOs
12. `application.properties` updates
13. Tests

### 5.5 Testing Strategy

- **RowMapper unit test**: Create a mock `ResultSet`, verify mapping to DTO
- **Repository test**: Use `@JdbcTest` or Testcontainers with real PostgreSQL; alternatively mock `JdbcTemplate` for unit tests
- **Service unit test**: Mock the repository, verify transactional behavior and exception handling
- **Controller test**: `@WebMvcTest` with `@MockBean` for the service; test all 6 endpoints including error cases
- **Existing test**: `AiApplicationTests.contextLoads()` will need a database connection. Either configure Testcontainers or accept it as an integration test that requires PostgreSQL.

### 5.6 Open Questions

1. **Caching**: Should the service layer include caching? If yes, a `CacheFacade` pattern is required per CLAUDE.md. This must be asked before implementing the service.
2. **API prefix**: The requirement says `/employees`. Should this be `/api/v1/employees` per the skill reference patterns? The requirement is explicit about `/employees`, so that should be honored unless the user wants a versioned path.
3. **Validation**: Should the create/update request DTOs have validation annotations (`@NotBlank`, `@Email`, `@DecimalMin`, etc.)? Strongly recommended but adds a dependency.
4. **Error response format**: Should a structured error response DTO (with timestamp, status, message) be used, or is a simple Map sufficient?
5. **Return type for create/update**: The endpoint returns `EmployeeCompanyDTO` (with company info and salary category), which means after an INSERT/UPDATE, the service must re-query with the JOIN to return the full DTO. This is intentional and correct.
6. **Existing `contextLoads` test**: Will fail without database config. Needs to be addressed (Testcontainers or skipped for now).
