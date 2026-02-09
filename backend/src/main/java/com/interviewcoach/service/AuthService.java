package com.interviewcoach.service;

import com.interviewcoach.dto.*;
import com.interviewcoach.entity.User;
import com.interviewcoach.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Authentication Service
 * 
 * This class contains the business logic for authentication.
 * It handles user registration (signup) and authentication (login).
 * 
 * Why use a Service layer?
 * - Separates business logic from controllers
 * - Makes code reusable and testable
 * - Controllers handle HTTP, Services handle business rules
 */
@Service
public class AuthService {
    
    // Inject the UserRepository to access the database
    private final UserRepository userRepository;
    
    /**
     * Constructor Injection
     * 
     * Spring automatically injects the UserRepository when creating this service.
     * This is the recommended way to inject dependencies.
     */
    @Autowired
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    /**
     * Register a new user
     * 
     * Steps:
     * 1. Check if email already exists
     * 2. Create new user entity
     * 3. Save to database
     * 4. Return success response
     * 
     * @param request The signup data from frontend
     * @return ApiResponse indicating success or failure
     */
    public ApiResponse signup(SignupRequest request) {
        
        // Step 1: Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.error("Email already registered. Please use a different email or login.");
        }
        
        // Step 2: Create new user entity
        User newUser = new User();
        newUser.setFullName(request.getFullName());
        newUser.setEmail(request.getEmail());
        
        // TODO: In production, encrypt the password!
        // Example: newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setPassword(request.getPassword()); // Plain text for demo
        
        // Step 3: Save to database
        User savedUser = userRepository.save(newUser);
        
        // Log for debugging
        System.out.println("New user registered: " + savedUser);
        
        // Step 4: Return success with user info (excluding password)
        UserResponse userResponse = new UserResponse(
            savedUser.getId(),
            savedUser.getFullName(),
            savedUser.getEmail()
        );
        
        return ApiResponse.success("Account created successfully! Welcome aboard!", userResponse);
    }
    
    /**
     * Authenticate a user
     * 
     * Steps:
     * 1. Find user by email
     * 2. Verify password matches
     * 3. Return success with user data
     * 
     * @param request The login credentials from frontend
     * @return ApiResponse indicating success or failure
     */
    public ApiResponse login(LoginRequest request) {
        
        // Step 1: Find user by email
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        
        // Check if user exists
        if (userOptional.isEmpty()) {
            // Don't reveal if email exists or not (security best practice)
            return ApiResponse.error("Invalid email or password. Please try again.");
        }
        
        User user = userOptional.get();
        
        // Step 2: Verify password
        // TODO: In production, use passwordEncoder.matches()
        // Example: if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
        if (!user.getPassword().equals(request.getPassword())) {
            return ApiResponse.error("Invalid email or password. Please try again.");
        }
        
        // Log for debugging
        System.out.println("User logged in: " + user.getEmail());
        
        // Step 3: Return success with user info
        UserResponse userResponse = new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail()
        );
        
        return ApiResponse.success("Login successful! Welcome back, " + user.getFullName() + "!", userResponse);
    }
}
