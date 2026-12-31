# Day 08 – Convert Monolith into Microservices

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- Independent Spring Boot services, separate ports and databases/schemas

## Exercises completed
1. student-service (8081), course-service (8082), marks-service (8083).
2. Separate controllers/services per service.
3. Separate schemas: studentdb, coursedb, marksdb.
4. Each service tested independently with Postman.

## How to run / verify
Run the three Capstone backend services and test `http://localhost:8081/api/students`, `:8082/api/courses`, `:8083/api/marks`.

## Expected output
Each service starts and responds independently; stopping one does not stop the others.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
