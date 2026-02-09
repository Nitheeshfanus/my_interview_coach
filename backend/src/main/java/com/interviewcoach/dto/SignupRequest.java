package com.interviewcoach.dto;

/**
 * Signup Request DTO (Data Transfer Object)
 * 
 * DTOs are used to transfer data between frontend and backend.
 * This separates the API request format from our database entity.
 * 
 * Benefits:
 * - Security: Don't expose internal entity structure
 * - Flexibility: API format can differ from database format
 * - Validation: Can add validation annotations here
 */
public class SignupRequest {
    
    private String fullName;
    private String email;
    private String password;
    
    // ===========================================
    // Constructors
    // ===========================================
    
    public SignupRequest() {
    }
    
    public SignupRequest(String fullName, String email, String password) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }
    
    // ===========================================
    // Getters and Setters
    // ===========================================
    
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
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
}
