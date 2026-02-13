package com.interviewcoach.controller;

import com.interviewcoach.dto.ApiResponse;
import com.interviewcoach.dto.DashboardStatsResponse;
import com.interviewcoach.dto.ResumeStatusResponse;
import com.interviewcoach.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dashboard Controller
 *
 * Protected endpoints for the dashboard page.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    /**
     * GET /api/dashboard/stats
     *
     * Returns interview statistics for the logged-in user.
     * For now, returns dummy values (will be connected to interview module later).
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        // TODO: Replace with real stats from interview module
        DashboardStatsResponse stats = new DashboardStatsResponse(0, 0, 0);
        return ResponseEntity.ok(stats);
    }

    /**
     * GET /api/dashboard/resume-status
     *
     * Returns whether the user has uploaded a resume.
     * For now, checks if user has filled profile fields as a proxy.
     */
    @GetMapping("/resume-status")
    public ResponseEntity<?> getResumeStatus() {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        // Check if user has filled out key profile fields as a proxy for resume
        boolean hasResume = user.getSkills() != null && !user.getSkills().isEmpty();
        
        ResumeStatusResponse response = new ResumeStatusResponse(hasResume);
        return ResponseEntity.ok(response);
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
