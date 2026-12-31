# Capstone Project - Student Management Microservices

**Roll Number:** 2300033474 | **Program:** Wipro TalentNext (WTN) Java Full Stack Phase 2

End-to-end full-stack application: React frontend + Spring Boot microservices
(Student, Course, Marks) with Eureka discovery, API Gateway, JWT security with
roles (Admin/Faculty/Student), Kafka events, Resilience4J circuit breaker,
MySQL (H2 fallback profile), Swagger documentation and JUnit/Mockito tests.

## Structure
```
Capstone_Project/
  Frontend/                 React + Vite app
  Backend/
    eureka-server/          8761
    api-gateway/            8080
    student-service/        8081
    course-service/         8082
    marks-service/          8083
  database/                 schema.sql, seed-data.sql
  postman/                  Postman collection JSON
  documentation/            architecture.md (diagram, endpoints, design)
```

## How to run
Prerequisites: Java 17, Maven, Node.js 18+. MySQL and Kafka are optional
(H2 profile + graceful Kafka handling).

Backend (each in its own terminal, in this order):
```bash
cd Backend/eureka-server   && mvn spring-boot:run
cd Backend/student-service && mvn spring-boot:run -Dspring-boot.run.profiles=h2
cd Backend/course-service  && mvn spring-boot:run -Dspring-boot.run.profiles=h2
cd Backend/marks-service   && mvn spring-boot:run -Dspring-boot.run.profiles=h2
cd Backend/api-gateway     && mvn spring-boot:run
```
For MySQL instead of H2, remove the profile flag and set username/password in
each `application.properties` (databases studentdb/coursedb/marksdb are
auto-created; see `database/schema.sql`).

Frontend:
```bash
cd Frontend
npm install
npm run dev        # http://localhost:5173
```

## Verify
- Eureka dashboard: http://localhost:8761 (3 services UP)
- Swagger: http://localhost:8081/swagger-ui.html (also 8082, 8083)
- Register an ADMIN user from the UI or Postman, login, then use Students/Courses/Marks.
- Postman: import `postman/WTN-Capstone-Postman-Collection.json`.
- Tests: `mvn test` inside each backend service.
