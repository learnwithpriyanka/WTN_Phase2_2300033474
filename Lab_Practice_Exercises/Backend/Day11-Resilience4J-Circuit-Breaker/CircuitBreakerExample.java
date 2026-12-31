package com.wtn.lab.day11;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service; import java.util.*;
@Service
public class CircuitBreakerExample {
    @CircuitBreaker(name="courseService", fallbackMethod="courseFallback")
    public Map<String,Object> courseSummary(Long studentId){
        // Real code calls course-service through OpenFeign (see Capstone student-service).
        return Map.of("studentId",studentId,"source","course-service");
    }
    public Map<String,Object> courseFallback(Long studentId, Throwable ex){
        return Map.of("studentId",studentId,"source","fallback",
            "message","Course service is temporarily unavailable, please try again later");
    }
}
// resilience4j.circuitbreaker.instances.courseService.failure-rate-threshold=50
// resilience4j.circuitbreaker.instances.courseService.wait-duration-in-open-state=10s
