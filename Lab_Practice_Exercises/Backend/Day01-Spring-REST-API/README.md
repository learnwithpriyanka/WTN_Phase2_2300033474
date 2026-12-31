# Day 01 – Spring REST API Fundamentals

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- Spring REST, HTTP methods, REST architecture, `@RestController`, `@RequestMapping`

## Exercises completed
1. Student model (studentId, studentName, department, email, marks).
2. StudentController with GET /students, GET /students/{id}, POST, PUT, DELETE.
3. All endpoints tested with Postman (see Capstone Postman collection).

## How to run / verify
Copy the Java files into a Spring Boot project (`spring-boot-starter-web`) and run the main class, or run the Capstone `student-service`. Test with Postman/curl.

## Expected output
CRUD operations work through REST APIs; POST returns 201, GET returns JSON list, DELETE returns 204.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
