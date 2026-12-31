package io.evently.events;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages="io.evently")
public class EventApplication { public static void main(String[] args) { SpringApplication.run(EventApplication.class,args); } }
