# Copilot Instructions for Orbis Demo Project

## Project Context
- **Framework**: Spring Boot 4.0.0 (Bleeding Edge/Experimental)
- **Language**: Java 25 (Bleeding Edge/Experimental)
- **Build Tool**: Maven
- **Key Dependencies**: `spring-boot-starter-webmvc`, `spring-boot-starter-security`

## Architecture & Patterns
- **Structure**: Standard Maven/Spring Boot directory layout.
  - Source: `src/main/java/orbis/demo`
  - Resources: `src/main/resources`
  - Tests: `src/test/java/orbis/demo`
- **Configuration**: 
  - Use `application.yaml` for application properties (not `.properties`).
  - Use type-safe configuration properties classes annotated with `@ConfigurationProperties` (e.g., `src/main/java/orbis/demo/api/Api.java`) rather than `@Value`.
- **Security**: Spring Security is on the classpath. Be mindful that endpoints are secured by default unless explicitly permitted in a `SecurityFilterChain` bean.

## Development Workflow
- **Build & Run**: Use the Maven wrapper.
  - Run app: `./mvnw spring-boot:run`
  - Run tests: `./mvnw test`
  - Clean build: `./mvnw clean install`
- **Testing**: 
  - Use JUnit 5 and `spring-boot-starter-test`.
  - Integration tests should use `@SpringBootTest`.

## Coding Conventions
- **Package Naming**: `orbis.demo` is the root package.
- **Java Features**: Since this project targets Java 25, feel free to use modern Java features (Records, Pattern Matching, Virtual Threads, etc.) where appropriate.
- **Dependency Injection**: Prefer constructor injection for Spring components.

## Key Files
- `src/main/java/orbis/demo/DemoApplication.java`: Main entry point.
- `src/main/java/orbis/demo/api/Api.java`: Example of external API configuration properties.
- `pom.xml`: Project dependencies and build configuration.
