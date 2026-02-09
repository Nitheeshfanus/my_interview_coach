package com.interviewcoach.controller;

import com.interviewcoach.dto.*;
import com.interviewcoach.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 * 
 * This controller handles all authentication-related HTTP requests.
 * It exposes REST API endpoints for signup and login.
 * 
 * Annotations explained:
 * - @RestController: Combines @Controller and @ResponseBody
 *   (returns JSON instead of view templates)
 * - @RequestMapping: Base path for all endpoints in this controller
 * - @CrossOrigin: Allows requests from frontend (different port/domain)
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Allow all origins for development
public class AuthController {
    
    // Inject the AuthService to handle business logic
    private final AuthService authService;
    
    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    /**
     * Health Check Endpoint
     * 
     * GET /api/auth/health
     * 
     * Simple endpoint to verify the API is running.
     * Useful for debugging and monitoring.
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Auth API is running!"));
    }
    
    /**
     * User Registration Endpoint
     * 
     * POST /api/auth/signup
     * 
     * Request body example:
     * {
     *   "fullName": "John Doe",
     *   "email": "john@example.com",
     *   "password": "secret123"
     * }
     * 
     * @param request The signup data from frontend
     * @return ApiResponse with success/error message
     */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse> signup(@RequestBody SignupRequest request) {
        
        // Log the request (don't log passwords in production!)
        System.out.println("Signup request received for: " + request.getEmail());
        
        // Delegate to service layer
        ApiResponse response = authService.signup(request);
        
        // Return appropriate HTTP status
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            // 400 Bad Request for validation errors
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * User Login Endpoint
     * 
     * POST /api/auth/login
     * 
     * Request body example:
     * {
     *   "email": "john@example.com",
     *   "password": "secret123"
     * }
     * 
     * @param request The login credentials from frontend
     * @return ApiResponse with success/error message and user data
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request) {
        
        // Log the request
        System.out.println("Login request received for: " + request.getEmail());
        
        // Delegate to service layer
        ApiResponse response = authService.login(request);
        
        // Return appropriate HTTP status
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            // 401 Unauthorized for invalid credentials
            return ResponseEntity.status(401).body(response);
        }
    }
}
