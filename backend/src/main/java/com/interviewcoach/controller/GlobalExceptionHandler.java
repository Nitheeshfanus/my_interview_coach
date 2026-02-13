package com.interviewcoach.controller;

import com.interviewcoach.dto.ApiResponse;
import com.interviewcoach.service.AuthService;
import com.interviewcoach.service.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Global Exception Handler
 * 
 * Converts exceptions to proper HTTP responses:
 * - 400 Bad Request - validation errors
 * - 401 Unauthorized - invalid credentials/token
 * - 409 Conflict - duplicate email
 * - 500 Internal Server Error - unexpected errors
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * Handle duplicate email (409 Conflict)
     */
    @ExceptionHandler(AuthService.DuplicateEmailException.class)
    public ResponseEntity<ApiResponse> handleDuplicateEmail(AuthService.DuplicateEmailException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    /**
     * Handle invalid credentials (401 Unauthorized)
     */
    @ExceptionHandler(AuthService.InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse> handleInvalidCredentials(AuthService.InvalidCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    /**
     * Handle invalid token (401 Unauthorized)
     */
    @ExceptionHandler(AuthService.InvalidTokenException.class)
    public ResponseEntity<ApiResponse> handleInvalidToken(AuthService.InvalidTokenException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    /**
     * Handle user not found (404 Not Found)
     */
    @ExceptionHandler(AuthService.UserNotFoundException.class)
    public ResponseEntity<ApiResponse> handleUserNotFound(AuthService.UserNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handle invalid resume (400 Bad Request)
     */
    @ExceptionHandler(ProfileService.InvalidResumeException.class)
    public ResponseEntity<ApiResponse> handleInvalidResume(ProfileService.InvalidResumeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handle file size exceeded (413 Payload Too Large)
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse> handleMaxSizeException(MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(ApiResponse.error("File size exceeds maximum limit of 5MB"));
    }
    
    /**
     * Handle all other exceptions (500 Internal Server Error)
     * 
     * Important: Don't expose internal details to clients
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGenericException(Exception ex) {
        // Log the actual error for debugging
        System.err.println("Unexpected error: " + ex.getMessage());
        ex.printStackTrace();
        
        // Return generic message to client (don't expose internals)
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred. Please try again later."));
    }
}
