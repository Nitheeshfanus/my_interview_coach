package com.interviewcoach.dto;

/**
 * User Response DTO
 * 
 * Used to send user data back to frontend.
 * IMPORTANT: This excludes the password for security!
 * 
 * Never send sensitive data (passwords, tokens) in responses
 * unless absolutely necessary.
 */
public class UserResponse {
    
    private Long id;
    private String fullName;
    private String email;
    // Note: NO password field here!
    
    // ===========================================
    // Constructors
    // ===========================================
    
    public UserResponse() {
    }
    
    public UserResponse(Long id, String fullName, String email) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
    }
    
    // ===========================================
    // Getters and Setters
    // ===========================================
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
}
