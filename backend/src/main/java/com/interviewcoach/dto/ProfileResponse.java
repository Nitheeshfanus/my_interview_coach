package com.interviewcoach.dto;

/**
 * Profile Response DTO
 *
 * Returns the logged-in user's profile details.
 */
public class ProfileResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String targetRole;
    private String experience;
    private String education;
    private String skills;
    private boolean hasResume;

    public ProfileResponse() {
    }

    public ProfileResponse(
            Long userId,
            String fullName,
            String email,
            String phone,
            String targetRole,
            String experience,
            String education,
            String skills,
            boolean hasResume
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.targetRole = targetRole;
        this.experience = experience;
        this.education = education;
        this.skills = skills;
        this.hasResume = hasResume;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public boolean isHasResume() {
        return hasResume;
    }

    public void setHasResume(boolean hasResume) {
        this.hasResume = hasResume;
    }
}
