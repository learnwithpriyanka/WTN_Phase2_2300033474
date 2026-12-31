package com.wtn.lab.day09;
import org.springframework.boot.*; import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
@SpringBootApplication @EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args){ SpringApplication.run(EurekaServerApplication.class,args); }
}
// application.properties: server.port=8761, eureka.client.register-with-eureka=false,
// eureka.client.fetch-registry=false
// Client side: spring-cloud-starter-netflix-eureka-client +
// eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
