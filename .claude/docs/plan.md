# Implementation Plan

**Status**: Complete

**Source research**: `.claude/docs/research.md`
**Summary**: Build a person management REST API backed by JdbcTemplate, joining a `company` and `employee` PostgreSQL table, with salary classification (HIGH/MEDIUM/LOW) via a CASE WHEN query.

---

## Annotation Key

Each step should be annotated by the human reviewer before implementation begins:

- `[ ]` -- not yet reviewed
- `[pass]` -- approved, implement as written
- `[fail]` -- rejected, do not implement (add a note explaining why)
- `[skip]` -- intentionally omitted from this run

---

## Steps

### Step 1: Add dependencies to `build.gradle.kts`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\build.gradle.kts`
- **Action**: Add the following two dependency blocks to the existing `dependencies { }` section:
  - `implementation("org.springframework.boot:spring-boot-starter-validation")` -- needed for `@Valid`, `@NotBlank`, `@Email`, `@DecimalMin` on request DTOs
  - `implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")` -- Swagger UI and OpenAPI 3 documentation
  - `testImplementation(platform("org.testcontainers:testcontainers-bom:1.20.4"))` -- Testcontainers BOM for version management (safety net in case Spring Boot 4.x BOM doesn't manage it)
  - `testImplementation("org.testcontainers:postgresql")` -- PostgreSQL Testcontainers module
  - `testImplementation("org.testcontainers:junit-jupiter")` -- JUnit 5 integration for Testcontainers
  - Do NOT add `spring-boot-starter-data-jpa` -- JdbcTemplate is already available transitively via `spring-boot-starter-session-jdbc`
- **Depends on**: none
- **Test**: `./gradlew dependencies --configuration compileClasspath` resolves without error; `./gradlew dependencies --configuration testRuntimeClasspath` shows `testcontainers` artifacts
- **Notes**: An explicit Testcontainers BOM is included as a safety net. If Spring Boot 4.x's dependency-management plugin already manages the version, the explicit BOM is harmless (the higher version wins). This avoids unresolved-version build failures.

---

### Step 2: Update `application.properties`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\resources\application.properties`
- **Action**: Append the following properties to the existing file (which currently only contains `spring.application.name=ai`):
  ```
  spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/person_mgmt}
  spring.datasource.username=${DB_USERNAME:postgres}
  spring.datasource.password=${DB_PASSWORD:postgres}
  spring.sql.init.mode=always
  spring.sql.init.encoding=UTF-8
  spring.sql.init.continue-on-error=false
  ```
  - Credentials use environment-variable placeholders with local-dev defaults
  - `spring.sql.init.mode=always` enables `schema.sql` and `data.sql` execution on startup
  - `spring.sql.init.encoding=UTF-8` ensures consistent character encoding
  - `spring.sql.init.continue-on-error=false` fails fast on SQL errors instead of silently swallowing them
- **Depends on**: none
- **Test**: File contains all six new properties in addition to the existing `spring.application.name=ai`
- **Notes**: The `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables must be set in any CI or production environment. The `spring.sql.init.platform` property is intentionally omitted; `schema.sql` and `data.sql` (without a platform suffix) are the standard names Spring Boot looks for. Tests using Testcontainers with `@DynamicPropertySource` will still trigger SQL init because `spring.sql.init.mode=always` carries over — this is intentional so integration tests get schema + seed data.

---

### Step 3: Create `schema.sql`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\resources\schema.sql`
- **Action**: Create a new file containing DDL for both tables:
  - `company` table: `id BIGSERIAL PRIMARY KEY`, `name VARCHAR(255) NOT NULL UNIQUE`, `industry VARCHAR(255) NOT NULL`, `location VARCHAR(255) NOT NULL`, `founded_year INTEGER NOT NULL`
  - `employee` table: `id BIGSERIAL PRIMARY KEY`, `name VARCHAR(255) NOT NULL`, `email VARCHAR(255) NOT NULL UNIQUE`, `designation VARCHAR(255) NOT NULL`, `salary DECIMAL(15,2) NOT NULL`, `company_id BIGINT NOT NULL`, plus a named foreign key constraint `fk_employee_company` referencing `company(id)`
  - Both `CREATE TABLE` statements must use `CREATE TABLE IF NOT EXISTS` for idempotency across restarts
  - `company` table must be defined before `employee` (foreign key dependency)
- **Depends on**: none
- **Test**: Application starts without SQL errors; both tables exist in the database
- **Notes**: `BIGSERIAL` is the PostgreSQL idiom for auto-incrementing `BIGINT`. Using `DECIMAL(15,2)` for salary maps directly to `BigDecimal` in Java. `company.name` must have a `UNIQUE` constraint so that `data.sql` can use `ON CONFLICT (name) DO NOTHING` for idempotent inserts.

---

### Step 4: Create `data.sql`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\resources\data.sql`
- **Action**: Create a new file containing INSERT statements:
  - Insert exactly 5 companies with **explicit `id` values** (1 through 5) so employee `company_id` references are deterministic: `INSERT INTO company (id, name, ...) VALUES (1, 'TechCorp', ...)`, etc. Companies: TechCorp (1, Technology, San Francisco, 2005), FinanceHub (2, Finance, New York, 1998), HealthPlus (3, Healthcare, Boston, 2010), EduWorld (4, Education, Chicago, 2015), GreenEnergy (5, Energy, Austin, 2012)
  - After all company inserts, add `SELECT setval('company_id_seq', (SELECT MAX(id) FROM company));` to keep the BIGSERIAL sequence in sync with the explicit IDs
  - Insert at least 15 employees distributed across all 5 companies, with salary spread across all three categories:
    - At least 5 employees with salary > 100000 (HIGH)
    - At least 5 employees with salary BETWEEN 50000 AND 100000 (MEDIUM)
    - At least 5 employees with salary < 50000 (LOW)
  - All `INSERT` statements must use `ON CONFLICT DO NOTHING` to be idempotent on repeated startups. For companies, conflict target is `(name)` (requires the UNIQUE constraint added in Step 3); for employees, conflict target is `(email)`
  - Company inserts must come before employee inserts
- **Depends on**: Step 3 (tables must exist, company.name UNIQUE constraint required for ON CONFLICT)
- **Test**: After application startup, querying `SELECT COUNT(*) FROM company` returns 5; `SELECT COUNT(*) FROM employee` returns at least 15
- **Notes**: Salary boundary values: exactly 50000 and exactly 100000 both classify as MEDIUM per the CASE WHEN definition (BETWEEN is inclusive). Include at least one employee at each boundary to make tests meaningful. Explicit company IDs ensure employee `company_id` foreign keys are predictable regardless of insertion order or sequence state.

---

### Step 5: Create `SalaryCategory` enum
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\model\SalaryCategory.java`
- **Action**: Create a new Java enum in package `com.claude.ai.model`:
  - Enum name: `SalaryCategory`
  - Constants: `HIGH`, `MEDIUM`, `LOW` (in that order)
  - No annotations needed (JPA `@Enumerated` is not applicable; mapping is done manually in the RowMapper)
  - No Lombok needed (enums do not benefit from it)
- **Depends on**: none
- **Test**: File compiles; `SalaryCategory.valueOf("HIGH")` returns `SalaryCategory.HIGH`
- **Notes**: The constant names must exactly match the strings returned by the CASE WHEN SQL expression (`'HIGH'`, `'MEDIUM'`, `'LOW'`), because the RowMapper will call `SalaryCategory.valueOf(rs.getString("salary_category"))`.

---

### Step 6: Create `EmployeeCompanyDTO`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\dto\EmployeeCompanyDTO.java`
- **Action**: Create a new class in package `com.claude.ai.dto`:
  - Annotations: `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` (all from Lombok)
  - Fields (in this order):
    - `Long employeeId`
    - `String employeeName`
    - `String employeeEmail`
    - `String employeeDesignation`
    - `BigDecimal employeeSalary` -- must be `java.math.BigDecimal`
    - `Long companyId`
    - `String companyName`
    - `String companyIndustry`
    - `String companyLocation`
    - `Integer companyFoundedYear`
    - `SalaryCategory salaryCategory` -- from `com.claude.ai.model.SalaryCategory`
- **Depends on**: Step 5
- **Test**: File compiles; a builder call setting all fields produces a non-null object with correct field values
- **Notes**: This is a read-only projection DTO, never persisted directly. `@Builder` is required so the RowMapper can construct instances fluently.

---

### Step 7: Create `EmployeeCreateRequest`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\dto\EmployeeCreateRequest.java`
- **Action**: Create a new class in package `com.claude.ai.dto`:
  - Annotations: `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` (Lombok); `@Builder` is optional but recommended for test construction
  - Fields with validation annotations (requires Step 1's `spring-boot-starter-validation`):
    - `@NotBlank String name`
    - `@NotBlank @Email String email`
    - `@NotBlank String designation`
    - `@NotNull @DecimalMin("0.01") BigDecimal salary`
    - `@NotNull Long companyId`
- **Depends on**: Step 1
- **Test**: File compiles; `@Valid` on a controller method parameter triggers constraint violations when fields are blank/null
- **Notes**: `@DecimalMin("0.01")` prevents zero or negative salary. Do not add `@Positive` from validation as `BigDecimal` uses `@DecimalMin`. `companyId` must exist in the `company` table -- this is enforced by the DB foreign key, not by a validator here.

---

### Step 8: Create `EmployeeCompanyRowMapper`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\mapper\EmployeeCompanyRowMapper.java`
- **Action**: Create a new class in package `com.claude.ai.mapper`:
  - Implements `org.springframework.jdbc.core.RowMapper<EmployeeCompanyDTO>`
  - Annotated with `@Component`
  - `@Slf4j` (Lombok) for logging
  - Single method: `EmployeeCompanyDTO mapRow(ResultSet rs, int rowNum) throws SQLException`
  - Mapping logic (column alias -> field):
    - `rs.getLong("employee_id")` -> `employeeId`
    - `rs.getString("employee_name")` -> `employeeName`
    - `rs.getString("employee_email")` -> `employeeEmail`
    - `rs.getString("employee_designation")` -> `employeeDesignation`
    - `rs.getBigDecimal("employee_salary")` -> `employeeSalary`
    - `rs.getLong("company_id")` -> `companyId`
    - `rs.getString("company_name")` -> `companyName`
    - `rs.getString("company_industry")` -> `companyIndustry`
    - `rs.getString("company_location")` -> `companyLocation`
    - `rs.getInt("company_founded_year")` -> `companyFoundedYear`
    - `SalaryCategory.valueOf(rs.getString("salary_category"))` -> `salaryCategory`
  - Build the result using `EmployeeCompanyDTO.builder()...build()`
- **Depends on**: Step 6, Step 5
- **Test**: Unit test with a mock `ResultSet` returns a correctly populated `EmployeeCompanyDTO`
- **Notes**: Column aliases must exactly match the SQL query aliases defined in the repository. `rs.getBigDecimal` is the correct JDBC method for `DECIMAL` columns -- do not use `rs.getDouble`.

---

### Step 9: Create `ResourceNotFoundException`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\exception\ResourceNotFoundException.java`
- **Action**: Create a new class in package `com.claude.ai.exception`:
  - Extends `RuntimeException`
  - Annotated with `@ResponseStatus(HttpStatus.NOT_FOUND)` from `org.springframework.web.bind.annotation`
  - Single constructor: `public ResourceNotFoundException(String message)` calling `super(message)`
  - No Lombok needed (simple exception class)
- **Depends on**: none
- **Test**: `throw new ResourceNotFoundException("Employee not found with id: 99")` produces an exception with `getMessage()` returning the expected string
- **Notes**: This exception is thrown by the service layer when `findById` returns no result. The `@ResponseStatus` annotation ensures Spring MVC maps it to HTTP 404 even without a `GlobalExceptionHandler`, but the handler in Step 10 provides a more structured response body.

---

### Step 10: Create `GlobalExceptionHandler`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\exception\GlobalExceptionHandler.java`
- **Action**: Create a new class in package `com.claude.ai.exception`:
  - Annotated with `@RestControllerAdvice` and `@Slf4j` (Lombok)
  - No constructor injection needed (no dependencies)
  - Handler methods (each returning `ResponseEntity<Map<String, Object>>`):
    - `handleResourceNotFound(ResourceNotFoundException ex)` -- annotated `@ExceptionHandler(ResourceNotFoundException.class)`, returns HTTP 404 with a body containing `status: 404`, `error: "Not Found"`, `message: ex.getMessage()`, `timestamp: Instant.now().toString()`
    - `handleValidationErrors(MethodArgumentNotValidException ex)` -- annotated `@ExceptionHandler(MethodArgumentNotValidException.class)`, returns HTTP 400 with a body containing `status: 400`, `error: "Bad Request"`, `message: "Validation failed"`, `errors: <list of field error messages>`
    - `handleGeneral(Exception ex)` -- annotated `@ExceptionHandler(Exception.class)`, logs the exception at ERROR level, returns HTTP 500 with a body containing `status: 500`, `error: "Internal Server Error"`, `message: "An unexpected error occurred"`
- **Depends on**: Step 9
- **Test**: MockMvc test hitting a non-existent employee ID returns HTTP 404 JSON body; sending invalid request body returns HTTP 400 JSON body
- **Notes**: Use `LinkedHashMap` to preserve field order in the response body. The `handleGeneral` catch-all must log the stack trace via `log.error("Unexpected error", ex)`.

---

### Step 11: Create `EmployeeRepository` interface
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\repository\EmployeeRepository.java`
- **Action**: Create a new interface in package `com.claude.ai.repository`:
  - No annotations on the interface itself
  - Method signatures:
    - `List<EmployeeCompanyDTO> findAllWithCompanyAndSalaryCategory()`
    - `Optional<EmployeeCompanyDTO> findByIdWithCompanyAndSalaryCategory(Long id)`
    - `List<EmployeeCompanyDTO> findBySalaryCategory(SalaryCategory category)`
    - `Long save(EmployeeCreateRequest request)` -- returns generated `id`
    - `int update(Long id, EmployeeCreateRequest request)` -- returns rows affected
    - `int deleteById(Long id)` -- returns rows affected
- **Depends on**: Step 5, Step 6, Step 7
- **Test**: File compiles; `EmployeeRepositoryImpl` in Step 12 satisfies this interface without compile error
- **Notes**: `findByIdWithCompanyAndSalaryCategory` returns `Optional<EmployeeCompanyDTO>` rather than a nullable reference, so the service layer can call `.orElseThrow()` cleanly. `save` returns `Long` (the generated key) rather than `int` rows-affected, because the service must re-query the new record using that ID.

---

### Step 12: Create `EmployeeRepositoryImpl`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\repository\EmployeeRepositoryImpl.java`
- **Action**: Create a new class in package `com.claude.ai.repository`:
  - Implements `EmployeeRepository`
  - Annotations: `@Repository`, `@RequiredArgsConstructor`, `@Slf4j`
  - Injected fields (via constructor, `@RequiredArgsConstructor`):
    - `final JdbcTemplate jdbcTemplate`
    - `final EmployeeCompanyRowMapper rowMapper`
  - Base JOIN + CASE WHEN SQL (define as a `private static final String` constant named `BASE_SELECT_SQL`):
    ```sql
    SELECT e.id AS employee_id, e.name AS employee_name, e.email AS employee_email,
           e.designation AS employee_designation, e.salary AS employee_salary,
           c.id AS company_id, c.name AS company_name, c.industry AS company_industry,
           c.location AS company_location, c.founded_year AS company_founded_year,
           CASE WHEN e.salary > 100000 THEN 'HIGH'
                WHEN e.salary BETWEEN 50000 AND 100000 THEN 'MEDIUM'
                ELSE 'LOW' END AS salary_category
    FROM employee e
    JOIN company c ON e.company_id = c.id
    ```
  - Method implementations:
    - `findAllWithCompanyAndSalaryCategory()`: executes `BASE_SELECT_SQL` with `jdbcTemplate.query(sql, rowMapper)`
    - `findByIdWithCompanyAndSalaryCategory(Long id)`: appends `WHERE e.id = ?`, uses `jdbcTemplate.query(sql, rowMapper, id)`, wraps result in `Optional` (return first element or empty)
    - `findBySalaryCategory(SalaryCategory category)`: translates enum to WHERE clause -- `HIGH` -> `WHERE e.salary > 100000`, `MEDIUM` -> `WHERE e.salary BETWEEN 50000 AND 100000`, `LOW` -> `WHERE e.salary < 50000`; use a `switch` expression on `category` with a `default` branch that throws `IllegalArgumentException` for safety (even though the enum is exhaustive)
    - `save(EmployeeCreateRequest request)`: uses `SimpleJdbcInsert` or `jdbcTemplate.update` with `GeneratedKeyHolder`; inserts into `employee` table; returns the generated `Long` id
    - `update(Long id, EmployeeCreateRequest request)`: executes UPDATE on `employee` table setting `name`, `email`, `designation`, `salary`, `company_id`; returns rows affected
    - `deleteById(Long id)`: executes `DELETE FROM employee WHERE id = ?`; returns rows affected
- **Depends on**: Step 8, Step 11
- **Test**: With a running PostgreSQL (or Testcontainers), all six methods return correct results; `findBySalaryCategory(HIGH)` returns only employees with salary > 100000
- **Notes**: Use `jdbcTemplate.query(sql, rowMapper, id)` (not the deprecated `new Object[]{id}` form). For `save`, using `GeneratedKeyHolder` with `jdbcTemplate.update(PreparedStatementCreator, KeyHolder)` is the JdbcTemplate idiom for retrieving generated keys. Do NOT use `SimpleJdbcInsert` unless it cleanly handles the key retrieval. Avoid `queryForObject` for single-row lookups -- it throws `EmptyResultDataAccessException` if no row is found; use `query` and return `Optional` from the list result instead.

---

### Step 13: Create `EmployeeService` interface
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\service\EmployeeService.java`
- **Action**: Create a new interface in package `com.claude.ai.service`:
  - No annotations on the interface itself
  - Method signatures:
    - `List<EmployeeCompanyDTO> getAllEmployees()`
    - `EmployeeCompanyDTO getEmployeeById(Long id)`
    - `List<EmployeeCompanyDTO> getEmployeesByCategory(SalaryCategory category)`
    - `EmployeeCompanyDTO createEmployee(EmployeeCreateRequest request)`
    - `EmployeeCompanyDTO updateEmployee(Long id, EmployeeCreateRequest request)`
    - `void deleteEmployee(Long id)`
- **Depends on**: Step 5, Step 6, Step 7
- **Test**: File compiles; `EmployeeServiceImpl` in Step 15 satisfies this interface without compile error
- **Notes**: The interface defines the contract only. No `@Transactional` on the interface -- annotations go on the implementation class.

---

### Step 14: DECISION POINT -- Caching

> **HARD STOP: The implementer must NOT proceed to Step 15 until the human answers this question.**

- **Status**: `[ ]`
- **Question for the human**: Should the service layer include caching?

  **Option A -- No caching**: `EmployeeServiceImpl` is a plain `@Service` class. No cache infrastructure is needed.

  **Option B -- Yes, add caching**: Per CLAUDE.md conventions, `@Cacheable`/`@CacheEvict`/`@CachePut` annotations may NOT be placed directly on `EmployeeServiceImpl`. A separate `EmployeeCacheFacade` class must be created that wraps the service and holds the cache annotations. This requires:
  - Adding `implementation("org.springframework.boot:spring-boot-starter-cache")` to `build.gradle.kts`
  - Adding cache configuration properties to `application.properties` (cache type, TTL, etc.)
  - Creating `com.claude.ai.cache.EmployeeCacheFacade` (Step 14b, inserted before Step 15)
  - `EmployeeController` injects `EmployeeCacheFacade` instead of `EmployeeService` directly -- or the facade implements `EmployeeService` and the controller still injects the interface

- **Action**: Annotate this step `[pass]` after deciding, and add a note: `"A"` or `"B"`. If `"B"`, also annotate Step 14b as `[pass]`.
- **Depends on**: Step 13
- **Test**: n/a (decision step only)
- **Notes**: The CLAUDE.md rule is explicit: cache annotations go ONLY on `CacheFacade` classes. If caching is chosen, plan steps 14b and 15 must be re-read in light of that decision.

---

### Step 14b: (CONDITIONAL) Create `EmployeeCacheFacade`
> Only implement this step if Step 14 decision is **Option B -- Yes, add caching**.

- **Status**: `[ ]`
- **File(s)**:
  - `C:\demo\claude\src\person-mgmt-feature\build.gradle.kts` (add cache dependency)
  - `C:\demo\claude\src\person-mgmt-feature\src\main\resources\application.properties` (add cache config)
  - `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\cache\EmployeeCacheFacade.java`
- **Action**:
  - In `build.gradle.kts`: add `implementation("org.springframework.boot:spring-boot-starter-cache")`
  - In `application.properties`: add `spring.cache.type=simple` (in-memory, no external dependency) or `spring.cache.type=caffeine` with appropriate Caffeine dependency if desired
  - Add `@EnableCaching` to `AiApplication.java`
  - Create `EmployeeCacheFacade` in `com.claude.ai.cache`:
    - Annotations: `@Component`, `@RequiredArgsConstructor`, `@Slf4j`
    - Inject `final EmployeeService employeeService` (the real impl)
    - Methods delegating to `employeeService`, with cache annotations:
      - `@Cacheable("employees") getAllEmployees()` delegates to `employeeService.getAllEmployees()`
      - `@Cacheable(value="employees", key="#id") getEmployeeById(Long id)` delegates to `employeeService.getEmployeeById(id)`
      - `@Cacheable(value="employeesByCategory", key="#category") getEmployeesByCategory(SalaryCategory category)`
      - `@CacheEvict(value={"employees","employeesByCategory"}, allEntries=true) createEmployee(...)` delegates and returns result
      - `@CachePut(value="employees", key="#id") updateEmployee(Long id, ...)` delegates and returns result; also `@CacheEvict` on the list caches
      - `@CacheEvict(value={"employees","employeesByCategory"}, allEntries=true) deleteEmployee(Long id)`
- **Depends on**: Step 13, Step 14 (decision B)
- **Test**: Calling `getAllEmployees()` twice only hits the repository once (verify via mock or log)
- **Notes**: Cache name strings must be consistent. `@CachePut` and `@CacheEvict` can be combined using `@Caching`. The controller injects `EmployeeCacheFacade` directly by type when this step is active.

---

### Step 15: Create `EmployeeServiceImpl`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\service\EmployeeServiceImpl.java`
- **Action**: Create a new class in package `com.claude.ai.service`:
  - Implements `EmployeeService`
  - Annotations: `@Service`, `@RequiredArgsConstructor`, `@Slf4j`
  - Injected field: `final EmployeeRepository employeeRepository`
  - Method implementations:
    - `getAllEmployees()`: annotated `@Transactional(readOnly = true)`; delegates to `employeeRepository.findAllWithCompanyAndSalaryCategory()`; logs count at DEBUG level
    - `getEmployeeById(Long id)`: annotated `@Transactional(readOnly = true)`; calls `employeeRepository.findByIdWithCompanyAndSalaryCategory(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id))`
    - `getEmployeesByCategory(SalaryCategory category)`: annotated `@Transactional(readOnly = true)`; delegates to `employeeRepository.findBySalaryCategory(category)`
    - `createEmployee(EmployeeCreateRequest request)`: annotated `@Transactional`; calls `employeeRepository.save(request)` to get generated `id`; then calls `getEmployeeById(id)` to return the full DTO with company info and salary category
    - `updateEmployee(Long id, EmployeeCreateRequest request)`: annotated `@Transactional`; first calls `getEmployeeById(id)` to verify existence (throws 404 if missing); calls `employeeRepository.update(id, request)`; then calls `getEmployeeById(id)` again to return the updated full DTO
    - `deleteEmployee(Long id)`: annotated `@Transactional`; first calls `getEmployeeById(id)` to verify existence (throws 404 if missing); then calls `employeeRepository.deleteById(id)`
- **Depends on**: Step 12, Step 13, Step 9, Step 14
- **Test**: Unit tests with a mocked `EmployeeRepository` verify: correct delegation, `ResourceNotFoundException` thrown for unknown IDs, `readOnly = true` on read methods
- **Notes**: `createEmployee` and `updateEmployee` perform a re-query after the write in order to return the full joined DTO (with company data and computed salary category). This is intentional and correct. Do NOT call `getEmployeeById` inside a `@Transactional` method if it also has `@Transactional(readOnly = true)` -- Spring will reuse the outer transaction, which is correct behavior here.

---

### Step 16: Create `EmployeeController`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\main\java\com\claude\ai\controller\EmployeeController.java`
- **Action**: Create a new class in package `com.claude.ai.controller`:
  - Annotations: `@RestController`, `@RequestMapping("/employees")`, `@RequiredArgsConstructor`, `@Tag(name = "Employee Management")`
  - OpenAPI annotations: `@Operation`, `@ApiResponse`, `@ApiResponses`, `@Parameter` on each endpoint
  - Injected field: `final EmployeeService employeeService` (CacheFacade is `@Primary` and implements `EmployeeService`)
  - Endpoints (all return `ResponseEntity<T>`, zero business logic):
    - `GET /employees` -- `@GetMapping`, calls `getAllEmployees()`, returns `ResponseEntity.ok(list)`
    - `GET /employees/{id}` -- `@GetMapping("/{id}")`, `@PathVariable Long id`, returns `ResponseEntity.ok(dto)`
    - `GET /employees/category/{category}` -- `@GetMapping("/category/{category}")`, `@PathVariable SalaryCategory category`, returns `ResponseEntity.ok(list)`
    - `POST /employees` -- `@PostMapping`, `@RequestBody @Valid EmployeeCreateRequest request`, returns `ResponseEntity.status(HttpStatus.CREATED).body(dto)`
    - `PUT /employees/{id}` -- `@PutMapping("/{id}")`, `@PathVariable Long id`, `@RequestBody @Valid EmployeeCreateRequest request`, returns `ResponseEntity.ok(dto)`
    - `DELETE /employees/{id}` -- `@DeleteMapping("/{id}")`, `@PathVariable Long id`, calls `deleteEmployee(id)`, returns `ResponseEntity.noContent().build()`
- **Depends on**: Step 15, Step 14b (if caching), Step 10
- **Test**: MockMvc tests verify HTTP status codes and response bodies for all 6 endpoints; `@MockBean` the service/facade
- **Notes**: The `GET /employees/category/{category}` path must be declared before `GET /employees/{id}` in the class, or use distinct path patterns, to avoid Spring MVC ambiguity. Using the explicit `/category/` prefix ensures no conflict. Spring will automatically deserialize the `{category}` path variable to `SalaryCategory` enum via `ConversionService` as long as the enum constant names match (HIGH, MEDIUM, LOW). DTOs use `@Schema` annotations for Swagger field descriptions and examples. An `OpenApiConfig` class in `com.claude.ai.config` provides API metadata (title, description, version, contact).

**Swagger endpoints**:
  - Swagger UI: `http://localhost:8080/swagger-ui.html`
  - OpenAPI JSON: `http://localhost:8080/api-docs`

---

### Step 17: Write `EmployeeCompanyRowMapperTest`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\test\java\com\claude\ai\mapper\EmployeeCompanyRowMapperTest.java`
- **Action**: Create a JUnit 5 unit test class in package `com.claude.ai.mapper`:
  - Plain unit test -- no `@SpringBootTest`, no `@ExtendWith(SpringExtension.class)`
  - Use Mockito to mock `java.sql.ResultSet`
  - Test method `mapRow_shouldMapAllFields_correctly()`:
    - Stub each `rs.getXxx("column_alias")` call with known values
    - Call `new EmployeeCompanyRowMapper().mapRow(mockRs, 0)`
    - Assert all fields on the returned `EmployeeCompanyDTO` match the stubbed values
    - Assert `salaryCategory` equals `SalaryCategory.HIGH` (or whichever matches the stubbed string)
  - Test method `mapRow_shouldHandleMediumSalaryCategory()`: stub `salary_category` as `"MEDIUM"`, assert `SalaryCategory.MEDIUM`
  - Test method `mapRow_shouldHandleLowSalaryCategory()`: stub `salary_category` as `"LOW"`, assert `SalaryCategory.LOW`
- **Depends on**: Step 8
- **Test**: `./gradlew test --tests "com.claude.ai.mapper.EmployeeCompanyRowMapperTest"` passes
- **Notes**: Use `Mockito.mock(ResultSet.class)` and `when(rs.getString("salary_category")).thenReturn("HIGH")`. Do not use `@MockBean` (that is Spring context-level); use plain `Mockito.mock()` in a unit test.

---

### Step 18: Write `EmployeeServiceImplTest`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\test\java\com\claude\ai\service\EmployeeServiceImplTest.java`
- **Action**: Create a JUnit 5 unit test class in package `com.claude.ai.service`:
  - Annotated with `@ExtendWith(MockitoExtension.class)`
  - `@Mock EmployeeRepository employeeRepository`
  - `@InjectMocks EmployeeServiceImpl employeeServiceImpl`
  - Test methods:
    - `getAllEmployees_shouldReturnAllEmployees()`: stub `findAllWithCompanyAndSalaryCategory()` to return a list of 2 DTOs; assert returned list size is 2
    - `getEmployeeById_shouldReturnEmployee_whenFound()`: stub `findByIdWithCompanyAndSalaryCategory(1L)` to return `Optional.of(dto)`; assert returned DTO matches
    - `getEmployeeById_shouldThrowResourceNotFoundException_whenNotFound()`: stub to return `Optional.empty()`; assert `assertThrows(ResourceNotFoundException.class, () -> service.getEmployeeById(99L))`
    - `createEmployee_shouldSaveAndReturnFullDTO()`: stub `save(request)` to return `1L`; stub `findByIdWithCompanyAndSalaryCategory(1L)` to return `Optional.of(dto)`; assert returned DTO is correct
    - `deleteEmployee_shouldThrowNotFound_whenEmployeeDoesNotExist()`: stub `findByIdWithCompanyAndSalaryCategory(99L)` to return `Optional.empty()`; assert `ResourceNotFoundException` is thrown
- **Depends on**: Step 15
- **Test**: `./gradlew test --tests "com.claude.ai.service.EmployeeServiceImplTest"` passes
- **Notes**: No database or Spring context needed. Tests verify service logic in isolation. Mockito is available transitively via `spring-boot-starter-webmvc-test`.

---

### Step 19: Write `EmployeeControllerTest`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\test\java\com\claude\ai\controller\EmployeeControllerTest.java`
- **Action**: Create a JUnit 5 MockMvc test class in package `com.claude.ai.controller`:
  - Annotated with `@WebMvcTest(EmployeeController.class)`
  - `@MockBean EmployeeService employeeService` (or `EmployeeCacheFacade` if caching was chosen in Step 14)
  - `@Autowired MockMvc mockMvc`
  - Test methods:
    - `getAllEmployees_returns200WithList()`: stub service to return 2-element list; `mockMvc.perform(get("/employees"))` asserts HTTP 200 and JSON array length 2
    - `getEmployeeById_returns200_whenFound()`: stub service to return a DTO for id=1; `get("/employees/1")` asserts HTTP 200 and correct `employeeId` in JSON
    - `getEmployeeById_returns404_whenNotFound()`: stub service to throw `ResourceNotFoundException`; `get("/employees/99")` asserts HTTP 404 and JSON body with `status: 404`
    - `getEmployeesByCategory_returns200()`: `get("/employees/category/HIGH")` asserts HTTP 200
    - `createEmployee_returns201_withValidBody()`: stub service `createEmployee` to return a DTO; `post("/employees")` with valid JSON body asserts HTTP 201
    - `createEmployee_returns400_withInvalidBody()`: `post("/employees")` with blank `name` asserts HTTP 400
    - `updateEmployee_returns200()`: stub service to return updated DTO; `put("/employees/1")` with valid body asserts HTTP 200
    - `deleteEmployee_returns204()`: `delete("/employees/1")` asserts HTTP 204 with no body
- **Depends on**: Step 16, Step 10
- **Test**: `./gradlew test --tests "com.claude.ai.controller.EmployeeControllerTest"` passes
- **Notes**: `@WebMvcTest` loads only the web layer; use `@MockBean` not `@Mock`. Use `MockMvcRequestBuilders` and `MockMvcResultMatchers`. Add `contentType(MediaType.APPLICATION_JSON)` on POST/PUT requests. Use `ObjectMapper` (autowired) to serialize request bodies.

---

### Step 20: Write `EmployeeRepositoryImplTest`
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\test\java\com\claude\ai\repository\EmployeeRepositoryImplTest.java`
- **Action**: Create an integration test class in package `com.claude.ai.repository`:
  - Uses Testcontainers to spin up a real PostgreSQL container
  - Annotated with `@SpringBootTest` and `@Testcontainers`
  - A `@Container static PostgreSQLContainer<?> postgres` field starts the container
  - A `@DynamicPropertySource` method registers `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password` from the container
  - `@Autowired EmployeeRepositoryImpl employeeRepository`
  - Test methods:
    - `findAllWithCompanyAndSalaryCategory_returnsNonEmptyList()`: asserts returned list is not empty (relies on `data.sql`)
    - `findByIdWithCompanyAndSalaryCategory_returnsEmployee_whenExists()`: uses a known id (e.g., 1); asserts `Optional` is present and `employeeId` matches
    - `findBySalaryCategory_HIGH_returnsOnlyHighSalaryEmployees()`: asserts all returned employees have salary > 100000
    - `save_andFindById_roundTrip()`: saves a new employee, retrieves by returned id, asserts fields match
    - `deleteById_removesEmployee()`: saves an employee, deletes it, asserts `findByIdWithCompanyAndSalaryCategory` returns empty
- **Depends on**: Step 1 (Testcontainers dependencies), Step 12
- **Test**: `./gradlew test --tests "com.claude.ai.repository.EmployeeRepositoryImplTest"` passes (requires Docker)
- **Notes**: Docker must be running for Testcontainers. The `@DynamicPropertySource` approach is the standard Spring Boot + Testcontainers pattern. `schema.sql` and `data.sql` will execute automatically because `spring.sql.init.mode=always` is set in `application.properties` (overridden datasource URL still triggers init).

---

### Step 21: Fix `AiApplicationTests` for database context
- **Status**: `[ ]`
- **File(s)**: `C:\demo\claude\src\person-mgmt-feature\src\test\java\com\claude\ai\AiApplicationTests.java`
- **Action**: Update the existing `AiApplicationTests.java` to use Testcontainers so that `contextLoads()` does not require a pre-existing PostgreSQL instance:
  - Add `@Testcontainers` annotation to the class
  - Add a `@Container static PostgreSQLContainer<?> postgres` field
  - Add a `@DynamicPropertySource static void overrideProps(DynamicPropertyRegistry registry)` method that sets `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password` from the container
  - The existing `contextLoads()` test method body remains empty
- **Depends on**: Step 1 (Testcontainers dependencies), Step 2 (application.properties)
- **Test**: `./gradlew test --tests "com.claude.ai.AiApplicationTests"` passes without a locally running PostgreSQL
- **Notes**: This is a modification to an existing file -- read the file before editing. The test currently has `@SpringBootTest` which loads the full application context; it will fail at datasource creation without a database. Testcontainers resolves this cleanly and is consistent with the CLAUDE.md "PostgreSQL only" rule.

---

## Summary Table

| Step | File | Action | Blocked By |
|------|------|--------|------------|
| 1 | `build.gradle.kts` | Add validation + Testcontainers deps | -- |
| 2 | `application.properties` | Add datasource + SQL init props | -- |
| 3 | `schema.sql` | Create DDL | -- |
| 4 | `data.sql` | Create seed data | 3 |
| 5 | `SalaryCategory.java` | Create enum | -- |
| 6 | `EmployeeCompanyDTO.java` | Create read DTO | 5 |
| 7 | `EmployeeCreateRequest.java` | Create write DTO with validation | 1, 6 |
| 8 | `EmployeeCompanyRowMapper.java` | Create RowMapper | 6, 5 |
| 9 | `ResourceNotFoundException.java` | Create custom exception | -- |
| 10 | `GlobalExceptionHandler.java` | Create error handler | 9 |
| 11 | `EmployeeRepository.java` | Create repository interface | 5, 6, 7 |
| 12 | `EmployeeRepositoryImpl.java` | Create JdbcTemplate impl | 8, 11 |
| 13 | `EmployeeService.java` | Create service interface | 5, 6, 7 |
| **14** | **-- DECISION --** | **Ask user about caching** | **13** |
| 14b | `EmployeeCacheFacade.java` | Create cache facade (if caching chosen) | 13, 14 |
| 15 | `EmployeeServiceImpl.java` | Create service impl | 12, 13, 9, 14 |
| 16 | `EmployeeController.java` | Create REST controller | 15, 14b, 10 |
| 17 | `EmployeeCompanyRowMapperTest.java` | Unit test RowMapper | 8 |
| 18 | `EmployeeServiceImplTest.java` | Unit test service | 15 |
| 19 | `EmployeeControllerTest.java` | MockMvc test controller | 16, 10 |
| 20 | `EmployeeRepositoryImplTest.java` | Integration test repository | 1, 12 |
| 21 | `AiApplicationTests.java` | Fix context load test for Testcontainers | 1, 2 |
