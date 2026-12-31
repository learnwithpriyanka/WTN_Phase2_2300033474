# API Gateway
Single entry point on port 8080. Routes /api/students/** and /api/auth/** to student-service, /api/courses/** to course-service, /api/marks/** to marks-service using Eureka discovery (`lb://`). Run after Eureka: `mvn spring-boot:run`.
