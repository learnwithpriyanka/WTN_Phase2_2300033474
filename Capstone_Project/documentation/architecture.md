# Architecture - Student Management Microservices

**Roll Number:** 2300033474 | **Program:** WTN Java Full Stack Phase 2

## Problem statement
Colleges manage student records, courses and marks in disconnected systems.
This capstone builds one end-to-end full-stack application where an Admin/Faculty
can register students, manage courses and record marks, with secure login,
independent microservices and event-driven communication.

## Architecture diagram
```mermaid
flowchart TD
    UI[React Frontend<br/>Vite - port 5173] -->|REST + JWT| GW[API Gateway<br/>Spring Cloud Gateway - 8080]
    GW -->|lb:// via Eureka| SS[Student Service<br/>8081]
    GW -->|lb:// via Eureka| CS[Course Service<br/>8082]
    GW -->|lb:// via Eureka| MS[Marks Service<br/>8083]
    SS -.registers.-> EU[Eureka Server<br/>8761]
    CS -.registers.-> EU
    MS -.registers.-> EU
    GW -.discovers.-> EU
    SS -->|OpenFeign + Resilience4J<br/>circuit breaker + fallback| CS
    SS -->|Kafka producer<br/>student-events| K[(Apache Kafka)]
    K -->|Kafka consumer| MS
    SS --> DB1[(MySQL studentdb)]
    CS --> DB2[(MySQL coursedb)]
    MS --> DB3[(MySQL marksdb)]
```

## Modules
| Module | Port | Responsibility |
|---|---|---|
| React Frontend | 5173 | Login, dashboard, student/course/marks pages |
| API Gateway | 8080 | Single entry point, routing, CORS |
| Eureka Server | 8761 | Service discovery |
| Student Service | 8081 | Student CRUD, JWT auth + roles, Kafka producer, circuit breaker |
| Course Service | 8082 | Course CRUD |
| Marks Service | 8083 | Marks CRUD, result/grade, Kafka consumer |

## Database design
Database-per-service: `studentdb.students`, `studentdb.app_users`,
`coursedb.courses`, `marksdb.marks` (see `../database/schema.sql`).
Services reference each other by id only (studentId, courseId) - no cross-database joins.

## REST API endpoints (through gateway, port 8080)
| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | /api/auth/register | Register user (ADMIN/FACULTY/STUDENT) | Public |
| POST | /api/auth/login | Login, returns JWT | Public |
| GET | /api/students | List students (pagination/sorting) | Authenticated |
| GET | /api/students/{id} | Student by id | Authenticated |
| GET | /api/students/search?name= | Search by name | Authenticated |
| POST/PUT | /api/students | Create/update student | ADMIN, FACULTY |
| DELETE | /api/students/{id} | Delete student | ADMIN |
| GET | /api/students/{id}/course-summary | Feign + circuit breaker demo | Authenticated |
| CRUD | /api/courses | Course management | - |
| CRUD | /api/marks, /api/marks/student/{id}/result | Marks + result | - |

## Kafka event
Topic `student-events`. On student registration, student-service publishes
`{"event":"STUDENT_REGISTERED","studentId":1,"studentName":"...","department":"CSE"}`
and marks-service consumes it. If Kafka is not running, publishing is logged
and skipped so registration never fails because of the broker.

## Security
Spring Security + JWT (HS256), BCrypt password hashing, stateless sessions,
role-based authorization (Admin/Faculty/Student). Unauthorized requests return 401/403.

## Resilience
Resilience4J circuit breaker on student-service -> course-service calls
(failure threshold 50%, wait 10s in OPEN state) with a fallback response.
States: CLOSED -> OPEN -> HALF_OPEN -> CLOSED.

## Testing
JUnit 5 + Mockito unit tests in each service (`mvn test`): creation, retrieval,
not-found, deletion, duplicate checks, grade/result calculation, fallback.
APIs verified with the Postman collection and Swagger UI.
