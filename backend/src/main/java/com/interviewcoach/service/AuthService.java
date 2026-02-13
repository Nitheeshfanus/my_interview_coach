package com.interviewcoach.service;

import com.interviewcoach.dto.*;
import com.interviewcoach.entity.User;
import com.interviewcoach.repository.UserRepository;
import com.interviewcoach.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Authentication Service
 * 
 * This class contains the business logic for authentication.
 * It handles user registration (signup) and authentication (login).
 * 
 * Security Features:
 * - Password hashing with BCrypt (10 rounds)
 * - JWT token generation for stateless authentication
 */
@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;
    
    public AuthService(
            UserRepository userRepository, 
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    
    /**
     * Register a new user
     * 
     * Steps:
     * 1. Check if email already exists
     * 2. Create new user entity with hashed password
     * 3. Save to database
     * 4. Generate JWT tokens
     * 5. Return auth response with tokens
     * 
     * @param request The signup data from frontend
     * @return AuthResponse with tokens and user info
     */
    public AuthResponse register(SignupRequest request) {
        // Check for duplicate email - throw exception for 409 Conflict
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered");
        }
        
        // Create new user with hashed password
        User newUser = new User();
        newUser.setFullName(request.getFullName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword())); // BCrypt hash
        
        // Save to database
        User savedUser = userRepository.save(newUser);
        
        // Log for debugging
        System.out.println("New user registered: " + savedUser.getEmail());
        
        // Generate tokens
        return generateAuthResponse(savedUser);
    }
    
    /**
     * Authenticate a user (Login)
     * 
     * Steps:
     * 1. Find user by email
     * 2. Verify password with BCrypt
     * 3. Generate JWT tokens
     * 4. Return auth response
     * 
     * @param request The login credentials from frontend
     * @return AuthResponse with tokens and user info
     */
    public AuthResponse login(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        
        // Verify password using BCrypt
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        // Log for debugging
        System.out.println("User logged in: " + user.getEmail());
        
        // Generate tokens
        return generateAuthResponse(user);
    }
    
    /**
     * Refresh access token using refresh token
     * 
     * @param refreshToken The refresh token
     * @return New AuthResponse with fresh access token
     */
    public AuthResponse refreshToken(String refreshToken) {
        // Validate refresh token
        if (!jwtService.isRefreshTokenValid(refreshToken)) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }
        
        // Extract user info from refresh token
        String email = jwtService.extractEmailFromRefreshToken(refreshToken);
        
        // Find user in database
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidTokenException("User not found"));
        
        // Generate new access token (keep same refresh token)
        String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail()
        );
        
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken) // Return same refresh token
                .expiresIn(accessTokenExpiration)
                .user(userResponse)
                .build();
    }
    
    /**
     * Get current user from user ID
     * 
     * @param userId The user's ID extracted from JWT
     * @return UserResponse with user data
     */
    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail()
        );
    }
    
    /**
     * Generate AuthResponse with JWT tokens
     */
    private AuthResponse generateAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());
        
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail()
        );
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(accessTokenExpiration)
                .user(userResponse)
                .build();
    }
    
    // ===========================================
    // Custom Exceptions
    // ===========================================
    
    public static class DuplicateEmailException extends RuntimeException {
        public DuplicateEmailException(String message) {
            super(message);
        }
    }
    
    public static class InvalidCredentialsException extends RuntimeException {
        public InvalidCredentialsException(String message) {
            super(message);
        }
    }
    
    public static class InvalidTokenException extends RuntimeException {
        public InvalidTokenException(String message) {
            super(message);
        }
    }
    
    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(String message) {
            super(message);
        }
    }
}
