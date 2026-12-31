package com.wtn.lab.day06;
import io.swagger.v3.oas.models.*; import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.*;
@Configuration
public class OpenApiConfig {
    @Bean OpenAPI studentApi(){ return new OpenAPI().info(new Info()
        .title("Student Management API").version("1.0")
        .description("WTN Phase 2 - Student, Course and Marks microservices")); }
}
// Dependency: org.springdoc:springdoc-openapi-starter-webmvc-ui:2.6.0
// Controller example:
// @Operation(summary="Get student by id")
// @ApiResponses({@ApiResponse(responseCode="200",description="Found"),
//                @ApiResponse(responseCode="404",description="Student not found")})
