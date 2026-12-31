# Backend · 13 topics, 55 exercises

[Lab index](../README.md) · Student Management System · Each list follows the exercise numbering in the handout.

## B01 · Spring REST API fundamentals

- [x] 1. Create a Spring Boot application. Model `studentId`, `studentName`, `department`, `email` and `marks`. Provide `GET /students`, `POST /students` and `GET`, `PUT`, `DELETE` on `/students/{id}` through `StudentController`.
- [x] 2. Exercise all five operations in Postman and verify records after each change.

## B02 · Spring Data JPA and MySQL

- [x] 1. Configure `studentdb` in `application.properties`. Map `Student` as an entity and use `StudentRepository extends JpaRepository` for `save`, `findAll`, `findById` and `deleteById`.
- [x] 2. Add `findByDepartment`, `findByStudentName` and `findByMarksGreaterThan`.
- [x] 3. Compare REST results with rows in MySQL.

## B03 · Advanced JPA

- [x] 1. Page through students, sort by name or marks, and filter by department.
- [x] 2. Map student–address one-to-one, department–students one-to-many and students–courses many-to-many.
- [x] 3. Implement custom JPQL queries and check the results against sample data.

## B04 · Exceptions and validation

- [x] 1. Define `StudentNotFoundException`, `DuplicateStudentException` and `InvalidMarksException`.
- [x] 2. Centralize error responses with `@ControllerAdvice` and `@ExceptionHandler`.
- [x] 3. Use `@Valid` and field constraints for a nonblank name, a valid email and marks from 0 through 100.

## B05 · Spring testing and mocking

- [x] 1. Set up JUnit tests for `StudentService`.
- [x] 2. Cover create, retrieve, missing student and delete cases.
- [x] 3. Isolate dependencies with Mockito `@Mock`, `@InjectMocks`, `when`, `thenReturn` and `verify`.
- [x] 4. Exercise REST requests and responses with MockMvc integration tests.

## B06 · OpenAPI

- [x] 1. Integrate Springdoc OpenAPI.
- [x] 2. Document the GET, POST, PUT and DELETE routes.
- [x] 3. Add descriptions, parameters, response codes and schemas.
- [x] 4. Execute the documented requests from Swagger UI.

## B07 · Introduction to microservices

- [x] 1. Build one application with student, course, marks and department modules.
- [x] 2. Identify dependencies between modules.
- [x] 3. Draw the monolithic architecture.
- [x] 4. Compare deployment, dependencies and failure handling in a monolith and in microservices.

## B08 · Split the monolith

- [x] 1. Create independent Spring Boot applications: Student on `8081`, Course on `8082`, Marks on `8083`.
- [x] 2. Give each application a controller and service layer.
- [x] 3. Configure a separate database or schema per service.
- [x] 4. Test each service independently using Postman.

## B09 · Netflix OSS and Spring Cloud

- [x] 1. Create a Eureka discovery server.
- [x] 2. Register Student Service.
- [x] 3. Register Course Service.
- [x] 4. Register Marks Service.
- [x] 5. Confirm all registrations in the Eureka dashboard.
- [x] 6. Demonstrate service communication with Spring Cloud LoadBalancer and OpenFeign.

## B10 · Spring Cloud Gateway

- [x] 1. Create a gateway application.
- [x] 2. Map `/api/students/**`, `/api/courses/**` and `/api/marks/**` to the appropriate services.
- [x] 3. Send the API requests through the gateway.
- [x] 4. Verify routing through service discovery.
- [x] 5. Compare direct service access with gateway access.

## B11 · Resilience4j circuit breaker

- [x] 1. Integrate Resilience4j into Student Service.
- [x] 2. Configure the breaker, failure threshold, wait duration and fallback.
- [x] 3. Simulate Course Service unavailability in the lab environment.
- [x] 4. Verify the fallback response.
- [x] 5. Demonstrate `CLOSED`, `OPEN` and `HALF_OPEN` behavior during failure and recovery.

## B12 · Event-driven services with Kafka

- [x] 1. Start the Kafka broker.
- [x] 2. Create the `student-events` topic.
- [x] 3. Implement a producer.
- [x] 4. Publish a student registration event.
- [x] 5. Implement a consumer.
- [x] 6. Receive and display the registration event.
- [x] 7. Connect Student Service to Marks Service through the topic and demonstrate delivery.

## B13 · GenAI and backend evaluation

- [x] 1. Generate sample REST API tests and check their expected responses.
- [x] 2. Explain a Spring Boot exception and verify suggested debugging steps.
- [x] 3. Generate SQL queries and verify their results.
- [x] 4. Review a service class and record proposed improvements.
- [x] 5. Complete the Student Management microservices mini-project with the three services, Eureka, gateway, Resilience4j, Kafka, MySQL, Swagger, JUnit and Mockito.

**Evidence:** source, GitHub link, Postman collection, database scripts and architecture diagram.
