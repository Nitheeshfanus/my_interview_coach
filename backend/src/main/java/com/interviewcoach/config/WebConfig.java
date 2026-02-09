package com.interviewcoach.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web Configuration
 * 
 * Configures CORS (Cross-Origin Resource Sharing) to allow
 * the frontend to communicate with the backend.
 * 
 * Why is CORS needed?
 * - Browser security blocks requests from different origins by default
 * - Frontend (e.g., localhost:5500) and backend (localhost:8080) are different origins
 * - CORS tells the browser which origins are allowed
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
            // Apply CORS to all endpoints
            .addMapping("/**")
            
            // Allow requests from any origin (for development)
            // In production, specify exact origins: .allowedOrigins("https://yourdomain.com")
            .allowedOrigins("*")
            
            // Allow these HTTP methods
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            
            // Allow these headers
            .allowedHeaders("*")
            
            // How long the browser should cache CORS config (in seconds)
            .maxAge(3600);
    }
}
