package com.interviewcoach;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Application Class
 * 
 * This is the entry point of our Spring Boot application.
 * The @SpringBootApplication annotation combines three annotations:
 * - @Configuration: Tags this class as a source of bean definitions
 * - @EnableAutoConfiguration: Tells Spring Boot to auto-configure based on dependencies
 * - @ComponentScan: Tells Spring to scan for components in this package and sub-packages
 */
@SpringBootApplication
public class AuthApplication {
    
    public static void main(String[] args) {
        // This starts the Spring Boot application
        SpringApplication.run(AuthApplication.class, args);
        
        // Log a helpful message
        System.out.println("\n========================================");
        System.out.println("  AI Interview Coach Backend Started!");
        System.out.println("========================================");
        System.out.println("  Server: http://localhost:8080");
        System.out.println("  H2 Console: http://localhost:8080/h2-console");
        System.out.println("  JDBC URL: jdbc:h2:mem:interviewcoachdb");
        System.out.println("========================================\n");
    }
}
