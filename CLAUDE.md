# CLAUDE.md

## Build & Test Commands

```bash
./gradlew build          # compile, test, and package
./gradlew test           # run all tests
./gradlew test --tests "com.claude.ai.SomeTest.methodName"  # run a single test
./gradlew bootRun        # start the application
./gradlew clean build    # full clean rebuild
```

## Tech Stack

- **Java 21** / **Spring Boot 4.0.5** / **Gradle 9.4.1** (Kotlin DSL)
- **Spring WebMVC** for REST controllers
- **Spring Session JDBC** for session management
- **PostgreSQL** runtime database
- **Lombok** for boilerplate reduction
- **JUnit 5** for testing

## Project Structure

- Base package: `com.claude.ai`
- Entry point: `AiApplication.java`
- Config: `src/main/resources/application.properties`
- Build config: `build.gradle.kts` (Kotlin DSL)

## Key Conventions

- Spring layering: controller -> service (interface + impl) -> repository.
- PostgreSQL only -- no H2 or embedded DBs.
- Use Lombok: `@Data`, `@Builder`, `@RequiredArgsConstructor`.
- No `System.out.println` -- use `@Slf4j`.
- No field-level `@Autowired` -- use constructor injection via `@RequiredArgsConstructor`.
- `@Transactional` only on service methods. Read-only methods use `@Transactional(readOnly = true)`.
- `@Cacheable`/`@CacheEvict`/`@CachePut` go ONLY on `CacheFacade` classes.
- Money/salary fields use `BigDecimal`.
- Enum columns use `@Enumerated(EnumType.STRING)`.
- Controllers return `ResponseEntity<T>`, inject service interface (not impl), zero business logic.

## Workflow

Features are built using agents in worktrees. One feature per worktree.

1. **researcher** (Opus, read-only) -- deep codebase analysis, produces `research.md`
2. **planner** (Sonnet) -- turns research into annotatable `plan.md`
3. **implementer** (Sonnet) -- executes annotated plan step by step
4. **code-reviewer** (Sonnet) -- structured review before commit

Use `spring-boot-engineer` skill for generating Spring Boot code.
