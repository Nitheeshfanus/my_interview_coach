package com.interviewcoach.dto;

/**
 * API Response DTO
 * 
 * Standard response format for all API endpoints.
 * This ensures consistent response structure across the application.
 * 
 * Example success response:
 * {
 *   "success": true,
 *   "message": "Login successful!",
 *   "data": { user object }
 * }
 * 
 * Example error response:
 * {
 *   "success": false,
 *   "message": "Invalid email or password",
 *   "data": null
 * }
 */
public class ApiResponse {
    
    // Indicates if the operation was successful
    private boolean success;
    
    // Human-readable message
    private String message;
    
    // Additional data (user info, etc.) - can be null
    private Object data;
    
    // ===========================================
    // Constructors
    // ===========================================
    
    public ApiResponse() {
    }
    
    public ApiResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.data = null;
    }
    
    public ApiResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
    
    // ===========================================
    // Static Factory Methods (convenient shortcuts)
    // ===========================================
    
    /**
     * Create a success response
     */
    public static ApiResponse success(String message) {
        return new ApiResponse(true, message);
    }
    
    /**
     * Create a success response with data
     */
    public static ApiResponse success(String message, Object data) {
        return new ApiResponse(true, message, data);
    }
    
    /**
     * Create an error response
     */
    public static ApiResponse error(String message) {
        return new ApiResponse(false, message);
    }
    
    // ===========================================
    // Getters and Setters
    // ===========================================
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Object getData() {
        return data;
    }
    
    public void setData(Object data) {
        this.data = data;
    }
}
