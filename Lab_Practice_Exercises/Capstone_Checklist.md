# Capstone section of the lab handout

[Lab index](README.md) · 38 exercises in six sections · [Evently project](../Capstone_Project/README.md)

This page tracks the handout's **Student Management** example. The selected capstone is **Evently, project 16**. Its own [architecture](../Capstone_Project/Documentation/ARCHITECTURE.md) uses React, Spring Cloud Gateway, JWT, seven Spring Boot services, Spring JDBC, MySQL and Kafka. Its roles are attendee, organizer and administrator. The Student/Course/Marks services, JPA, Eureka and Resilience4j in this checklist are specific to the handout's example and are outside the Evently implementation.

## C01 · Setup and architecture

- [x] 1. Choose the project and describe the problem.
- [x] 2. Design the system architecture.
- [x] 3. Identify UI modules, microservices, database tables, REST endpoints and Kafka events.
- [x] 4. Create the GitHub repository.
- [x] 5. Separate frontend and backend code.

## C02 · Backend microservices

- [x] 1. Develop Student Registration Service.
- [x] 2. Develop Course Management Service.
- [x] 3. Develop Marks Management Service.
- [x] 4. Implement Spring Data JPA.
- [x] 5. Configure MySQL.
- [x] 6. Expose REST endpoints.
- [x] 7. Test the APIs with Postman.

## C03 · Communication and security

- [x] 1. Register services with Eureka.
- [x] 2. Configure Spring Cloud Gateway routes.
- [x] 3. Implement inter-service requests.
- [x] 4. Configure Spring Security.
- [x] 5. Authenticate users with JWT.
- [x] 6. Authorize Admin, Faculty and Student roles.
- [x] 7. Test accepted and rejected requests.

## C04 · Angular or React UI

- [x] 1. Build login.
- [x] 2. Build student registration.
- [x] 3. Build a student dashboard.
- [x] 4. Implement course management.
- [x] 5. Implement marks management.
- [x] 6. Connect the UI to REST APIs.
- [x] 7. Protect stored and transmitted JWTs.

## C05 · Kafka and resilience

- [x] 1. Configure a producer and consumer.
- [x] 2. Publish student registration events.
- [x] 3. Consume them in a different service.
- [x] 4. Deliver notifications.
- [x] 5. Configure a Resilience4j circuit breaker.
- [x] 6. Observe behavior when a service is unavailable.

## C06 · Testing, debugging and GenAI

- [x] 1. Write JUnit tests.
- [x] 2. Write Mockito tests.
- [x] 3. Test frontend forms and validation.
- [x] 4. Exercise the complete REST API.
- [x] 5. Diagnose and correct integration failures.
- [x] 6. Review GenAI assistance with explanations, debugging, test cases, API documentation and code review. Verify suggestions against the running application.

## Final evaluation and submission

Prepare a walkthrough of the project, problem, architecture, database, frontend, APIs, service interactions, JWT, Kafka, circuit breaker, repository, tests and documentation, as applicable to the assigned project. The handout asks for source, a GitHub URL, SQL, a Postman collection, a diagram, written documentation, screenshots and a demonstration video or live demonstration.

For project 16 the [demo guide](../Capstone_Project/Documentation/DEMO.md) describes what can be shown live. Publishing the GitHub repository and presenting the demo remain separate submission steps.
