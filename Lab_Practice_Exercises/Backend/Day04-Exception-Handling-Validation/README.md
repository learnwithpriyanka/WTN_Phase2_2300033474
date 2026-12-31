# Day 04 – Exception Handling and REST API Validation

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- Custom exceptions, `@ControllerAdvice`, Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@Min/@Max`)

## Exercises completed
1. StudentNotFoundException, DuplicateStudentException, InvalidMarksException.
2. GlobalExceptionHandler returning a consistent error JSON.
3. Validation: name not empty, valid email, marks 0–100.

## How to run / verify
POST an invalid student (empty name / marks 150) and observe HTTP 400 with field messages; GET a missing id for 404.

## Expected output
Invalid input is rejected with clear messages instead of a stack trace; missing student returns 404 JSON.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
