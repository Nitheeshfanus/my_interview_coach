package com.interviewcoach.controller;

import com.interviewcoach.dto.ApiResponse;
import com.interviewcoach.dto.ProfileResponse;
import com.interviewcoach.dto.ProfileUpdateRequest;
import com.interviewcoach.dto.ResumeUploadResponse;
import com.interviewcoach.entity.User;
import com.interviewcoach.service.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Profile Controller
 *
 * Protected endpoints for the logged-in user's profile.
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /**
     * GET /api/profile/me
     *
     * Returns the current user's profile.
     */
    @GetMapping("/me")
    public ResponseEntity<?> getProfile() {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        ProfileResponse response = profileService.getProfile(user.getId());
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/profile/me
     *
     * Updates the current user's profile.
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(@RequestBody ProfileUpdateRequest request) {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        ProfileResponse response = profileService.updateProfile(user.getId(), request);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/profile/{userId}/upload-resume
     *
     * Upload or replace user's resume (PDF only, max 5MB).
     */
    @PostMapping(value = "/{userId}/upload-resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadResume(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file) {
        
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        // Ensure user can only upload their own resume
        if (!user.getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You can only upload your own resume"));
        }

        try {
            ResumeUploadResponse response = profileService.uploadResume(userId, file);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to process file"));
        }
    }

    /**
     * GET /api/profile/{userId}/resume-status
     *
     * Check if user has uploaded a resume.
     */
    @GetMapping("/{userId}/resume-status")
    public ResponseEntity<?> getResumeStatus(@PathVariable Long userId) {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        boolean hasResume = profileService.hasResume(userId);
        return ResponseEntity.ok(ApiResponse.success(hasResume ? "Resume uploaded" : "No resume"));
    }

    /**
     * GET /api/profile/{userId}/download-resume
     *
     * Download user's resume as PDF.
     */
    @GetMapping("/{userId}/download-resume")
    public ResponseEntity<?> downloadResume(@PathVariable Long userId) {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        // Ensure user can only download their own resume
        if (!user.getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You can only download your own resume"));
        }

        return profileService.getResume(userId)
                .map(resume -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header("Content-Disposition", "attachment; filename=\"" + resume.getFileName() + "\"")
                        .body(resume.getData()))
                .orElse(ResponseEntity.notFound().build());
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User)) {
            return null;
        }

        return (User) principal;
    }
}
