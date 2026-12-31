package io.evently.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages="io.evently")
public class AuthApplication { public static void main(String[] args) { SpringApplication.run(AuthApplication.class,args); } }
