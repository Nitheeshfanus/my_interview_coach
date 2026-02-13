package com.interviewcoach.controller;

import com.interviewcoach.dto.*;
import com.interviewcoach.entity.User;
import com.interviewcoach.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 * 
 * REST API endpoints for authentication:
 * - POST /api/auth/register - Register new user
 * - POST /api/auth/login - Authenticate user
 * - POST /api/auth/refresh - Refresh access token
 * - GET /api/auth/me - Get current user (protected)
 * - GET /api/auth/health - Health check
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    /**
     * Health Check Endpoint
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Auth API is running!"));
    }
    
    /**
     * User Registration Endpoint
     * POST /api/auth/register
     * 
     * Request: { fullName, email, password }
     * Response: { accessToken, refreshToken, user }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody SignupRequest request) {
        System.out.println("Registration request for: " + request.getEmail());
        
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Backward compatible signup endpoint
     * POST /api/auth/signup
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        return register(request);
    }
    
    /**
     * User Login Endpoint
     * POST /api/auth/login
     * 
     * Request: { email, password }
     * Response: { accessToken, refreshToken, user }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        System.out.println("Login request for: " + request.getEmail());
        
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Refresh Token Endpoint
     * POST /api/auth/refresh
     * 
     * Request: { refreshToken }
     * Response: { accessToken, refreshToken, user }
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get Current User (Protected Route)
     * GET /api/auth/me
     * 
     * Requires: Authorization: Bearer <access_token>
     * Response: { id, fullName, email }
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        // Get authenticated user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }
        
        // Principal is the User entity set in JwtAuthenticationFilter
        User user = (User) authentication.getPrincipal();
        
        UserResponse userResponse = authService.getCurrentUser(user.getId());
        return ResponseEntity.ok(userResponse);
    }
}

