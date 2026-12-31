# Day 11 – Circuit Breaker using Resilience4J

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- Circuit breaker states CLOSED/OPEN/HALF_OPEN, failure threshold, wait duration, fallback

## Exercises completed
1. Integrated Resilience4J in student-service for course-service calls.
2. Configured failure-rate threshold and wait duration.
3. Simulated course-service failure and verified fallback response.

## How to run / verify
Stop course-service, call `GET /api/students/{id}/course-summary` repeatedly and watch fallback + `/actuator/health`.

## Expected output
Instead of errors/timeouts, a graceful fallback message is returned; breaker opens then half-opens.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
