# Day 05 – Spring Testing and Mocking

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- JUnit 5, Mockito (`@Mock`, `@InjectMocks`, `when/thenReturn`, `verify`), MockMvc

## Exercises completed
1. Unit tests for StudentService: create, retrieve, not-found, delete.
2. Mockito mocking of the repository.
3. MockMvc integration test for REST endpoints.

## How to run / verify
`mvn test` inside a service module (Capstone student-service contains the full test suite).

## Expected output
All tests pass (green); service logic is verified without a real database.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
