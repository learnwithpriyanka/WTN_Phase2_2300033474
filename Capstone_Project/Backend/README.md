# Capstone Backend – Student Management Microservices

| Service | Port | Database | Responsibility |
|---|---|---|---|
| eureka-server | 8761 | – | Service discovery |
| api-gateway | 8080 | – | Single entry point, routing, CORS |
| student-service | 8081 | studentdb | Student CRUD, JWT auth (Admin/Faculty/Student), Kafka producer, Resilience4J |
| course-service | 8082 | coursedb | Course CRUD |
| marks-service | 8083 | marksdb | Marks CRUD, result/grade, Kafka consumer |

## Run order
1. (Optional) MySQL + Kafka. Without MySQL use the `h2` profile; without Kafka
   the application still runs (events are logged and skipped).
2. `cd eureka-server && mvn spring-boot:run`
3. `cd student-service && mvn spring-boot:run -Dspring-boot.run.profiles=h2`
4. `cd course-service && mvn spring-boot:run -Dspring-boot.run.profiles=h2`
5. `cd marks-service && mvn spring-boot:run -Dspring-boot.run.profiles=h2`
6. `cd api-gateway && mvn spring-boot:run`

Verify: Eureka dashboard http://localhost:8761, gateway http://localhost:8080/api/courses,
Swagger http://localhost:8081/swagger-ui.html (also 8082, 8083).

Tests: `mvn test` inside each service.
