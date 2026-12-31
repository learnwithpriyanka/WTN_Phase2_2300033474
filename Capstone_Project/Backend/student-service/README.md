# Student Service (port 8081)
Student registration/CRUD, JWT authentication with roles (ADMIN/FACULTY/STUDENT),
Kafka producer for `student-events`, OpenFeign call to course-service protected by
Resilience4J circuit breaker with fallback, OpenAPI/Swagger, validation and global
exception handling.

Run (MySQL): `mvn spring-boot:run`  
Run (no MySQL, H2): `mvn spring-boot:run -Dspring-boot.run.profiles=h2`  
Swagger: http://localhost:8081/swagger-ui.html  
Tests: `mvn test`
