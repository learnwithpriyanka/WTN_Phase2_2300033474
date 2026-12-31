# Day 09 – Netflix OSS and Spring Cloud (Eureka)

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- Eureka discovery server, `@EnableEurekaServer`, client registration, OpenFeign + LoadBalancer

## Exercises completed
1. Created Eureka server on 8761.
2. Registered student/course/marks services.
3. Verified instances on the Eureka dashboard.
4. Service-to-service call with OpenFeign (student-service -> course-service).

## How to run / verify
Start eureka-server first, then the three services; open http://localhost:8761.

## Expected output
Dashboard shows STUDENT-SERVICE, COURSE-SERVICE, MARKS-SERVICE as UP.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
