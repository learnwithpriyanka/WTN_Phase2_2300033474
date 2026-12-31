# Monolith vs Microservices
```mermaid
flowchart TD
  UI[React Frontend] --> MONO[Monolith Spring Boot App]
  MONO --> SM[Student Module]; MONO --> CM[Course Module]
  MONO --> MM[Marks Module]; MONO --> DM[Department Module]
  MONO --> DB[(Single MySQL DB)]
```
| Aspect | Monolith | Microservices |
|---|---|---|
| Deployment | One unit | Each service independently |
| Database | Shared | Database per service |
| Scaling | Whole app | Only busy service |
| Failure | Can bring down everything | Isolated, fallback possible |
| Complexity | Simple to start | Needs discovery, gateway, tracing |
Dependencies found: Marks -> Student, Course; Enrolment -> Student, Course.
These become REST/Kafka communication after the split (Day 08-12).
