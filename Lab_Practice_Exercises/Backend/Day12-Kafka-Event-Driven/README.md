# Day 12 – Event-Driven Microservices using Apache Kafka

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- Kafka producer/consumer, topic `student-events`, event-driven workflow

## Exercises completed
1. Topic student-events.
2. Producer sends student registration event from student-service.
3. Consumer in marks-service receives and logs/creates a marks placeholder.
4. Code is graceful when Kafka broker is absent (event publishing is logged, registration still succeeds).

## How to run / verify
Optional: start Kafka on localhost:9092, register a student, watch marks-service logs. Without Kafka the app still runs.

## Expected output
Registration event flows Student -> Kafka -> Marks; without broker, a warning is logged and API still returns 201.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
