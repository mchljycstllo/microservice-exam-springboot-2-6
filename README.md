# microservice-exam-springboot-2-6

Customer Account Service is a Java microservice for a coding exam. Phase 1 provides the application bootstrap and in-memory database configuration. Account creation (`POST /api/v1/account`) and customer inquiry (`GET /api/v1/account/{customerNumber}`) are planned for a later phase.

## Prerequisites

- Java 8 JDK. The project was verified with Azul Zulu `1.8.0_492`.
- Maven. The project was verified with Maven `3.10.2`. Use `mvn -version` to confirm that Maven is running on Java 8.
- Spring Boot `2.6.15` manages Spring Data JPA, Hibernate, Bean Validation, H2, JUnit 5 and Mockito.

## Build, test and run

```sh
mvn clean compile
mvn test
mvn clean verify
java -jar target/customer-account-service-0.0.1-SNAPSHOT.jar
```

`mvn test` runs the automated test suite when test sources are present. Phase 1 includes the test dependencies and currently has zero test cases.

The application listens on port `8080`. `curl -i http://localhost:8080/` should return HTTP `404` during Phase 1. Stop the application with `Ctrl+C`.

## Development database

H2 runs in memory at `jdbc:h2:mem:accountdb` with driver `org.h2.Driver`, username `sa` and an empty password. Hibernate uses `create-drop` and Open Session in View is disabled. **Database contents are lost when the application stops.**

The H2 console is disabled by default. For local development, start the application with `--server.address=127.0.0.1 --spring.h2.console.enabled=true` after the JAR path, then open `http://127.0.0.1:8080/h2-console` and use the connection settings above.
