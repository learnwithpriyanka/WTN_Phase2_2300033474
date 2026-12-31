# Day 10 – Spring Cloud Gateway

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- API Gateway routing, discovery-based routing (`lb://`), single entry point

## Exercises completed
1. Gateway on 8080.
2. Routes /api/students/**, /api/courses/**, /api/marks/**.
3. All requests sent through gateway and compared with direct access.

## How to run / verify
Start Eureka + services + gateway, call `http://localhost:8080/api/students`.

## Expected output
Same response through gateway as direct service call; frontend needs only one base URL.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
