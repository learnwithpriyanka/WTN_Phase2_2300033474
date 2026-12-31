package com.wtn.capstone.student.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class OpenApiConfig {
    @Bean public OpenAPI api() {
        return new OpenAPI().info(new Info().title("Student Service API").version("1.0")
            .description("WTN Java FS Phase 2 Capstone - Roll 2300033474"));
    }
}
