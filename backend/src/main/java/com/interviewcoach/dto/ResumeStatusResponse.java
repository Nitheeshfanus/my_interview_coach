package com.interviewcoach.dto;

/**
 * Resume Status Response DTO
 *
 * Returns whether the user has uploaded a resume.
 */
public class ResumeStatusResponse {

    private boolean hasResume;

    public ResumeStatusResponse() {
    }

    public ResumeStatusResponse(boolean hasResume) {
        this.hasResume = hasResume;
    }

    public boolean isHasResume() {
        return hasResume;
    }

    public void setHasResume(boolean hasResume) {
        this.hasResume = hasResume;
    }
}
