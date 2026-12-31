# WTN Phase 2 - Java Full Stack Submission

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack - Phase 2 (Milestones 1 & 2 + Capstone)

## Repository structure
```
WTN_Phase2_2300033474/
  Lab_Practice_Exercises/
    Backend/            Days 01-13: Spring REST, JPA, JPA Advanced, Exception
                        Handling/Validation, Testing/Mockito, OpenAPI,
                        Microservices intro, Monolith->Microservices, Eureka,
                        Gateway, Resilience4J, Kafka, GenAI evaluation
    React/              Days 14-22: setup, components, props/state, events/refs,
                        forms, HOC/render props, Context/Router, NodeJS, API integration
    TypeScript-Angular/ Days 23-32: TypeScript, Angular CLI, binding, directives/
                        pipes, communication, lifecycle, services/DI, routing/REST,
                        forms, Angular Material
  Capstone_Project/
    Frontend/           React + Vite (login, dashboard, students, courses, marks)
    Backend/            eureka-server, api-gateway, student-service,
                        course-service, marks-service (Spring Boot microservices)
    database/           schema.sql + seed-data.sql
    postman/            Postman collection
    documentation/      architecture.md with diagram
  README.md
```
Every lab folder contains a README (concepts, exercises completed, how to run,
expected output) with the source code for that day.

## Capstone - Student Management Microservices
React frontend talking through a Spring Cloud Gateway to three Spring Boot
microservices (Student 8081, Course 8082, Marks 8083) registered with Eureka
(8761), JWT authentication with Admin/Faculty/Student roles, Kafka
`student-events` producer/consumer, Resilience4J circuit breaker with
fallback, MySQL with an H2 fallback profile, Swagger/OpenAPI docs and
JUnit + Mockito tests. Full run steps: `Capstone_Project/README.md`.

## Evaluation criteria checklist
| Criteria | Where it is covered |
|---|---|
| Program implementation | Lab exercises Days 01-32 + complete Capstone source code |
| Successful execution | Run steps in each README; H2 profile runs without MySQL; frontend demo fallback |
| Output and screenshots | Expected output documented per lab; Swagger UI, Eureka dashboard, Postman collection |
| Understanding and explanation | Concepts + notes in every lab README; architecture documentation |
| GitHub submission | This repository with the expected structure |

Capstone demonstration points: project introduction, problem statement,
architecture diagram, database design, frontend, REST APIs, microservices
communication (Feign + Gateway + Eureka), JWT authentication, Kafka
integration, circuit breaker, GitHub repository, testing and documentation -
all covered in `Capstone_Project/documentation/architecture.md`.
