package com.interviewcoach.dto;

/**
 * Refresh Token Request DTO
 * 
 * Used when requesting a new access token using a refresh token.
 * 
 * Request body example:
 * {
 *   "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
 * }
 */
public class RefreshTokenRequest {
    
    private String refreshToken;
    
    // ===========================================
    // Constructors
    // ===========================================
    
    public RefreshTokenRequest() {
    }
    
    public RefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }
    
    // ===========================================
    // Getters and Setters
    // ===========================================
    
    public String getRefreshToken() {
        return refreshToken;
    }
    
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
