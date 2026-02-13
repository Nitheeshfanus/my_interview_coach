package com.interviewcoach.service;

import com.interviewcoach.dto.ProfileResponse;
import com.interviewcoach.dto.ProfileUpdateRequest;
import com.interviewcoach.dto.ResumeUploadResponse;
import com.interviewcoach.entity.Resume;
import com.interviewcoach.entity.User;
import com.interviewcoach.repository.ResumeRepository;
import com.interviewcoach.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Profile Service
 *
 * Handles profile read/update logic for the logged-in user.
 */
@Service
public class ProfileService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String PDF_CONTENT_TYPE = "application/pdf";

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;

    public ProfileService(UserRepository userRepository, ResumeRepository resumeRepository) {
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
    }

    public ProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthService.UserNotFoundException("User not found"));

        return mapToResponse(user);
    }

    public ProfileResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthService.UserNotFoundException("User not found"));

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setTargetRole(request.getTargetRole());
        user.setExperience(request.getExperience());
        user.setEducation(request.getEducation());
        user.setSkills(request.getSkills());

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    private ProfileResponse mapToResponse(User user) {
        boolean hasResume = resumeRepository.existsByUserId(user.getId());
        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getTargetRole(),
                user.getExperience(),
                user.getEducation(),
                user.getSkills(),
                hasResume
        );
    }

    // ===========================================
    // Resume Upload Methods
    // ===========================================

    /**
     * Upload or replace resume for a user.
     * Validates PDF type and max 5MB size.
     */
    @Transactional
    public ResumeUploadResponse uploadResume(Long userId, MultipartFile file) throws IOException {
        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new AuthService.UserNotFoundException("User not found");
        }

        // Validate file is not empty
        if (file.isEmpty()) {
            throw new InvalidResumeException("File is empty");
        }

        // Validate content type is PDF
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase(PDF_CONTENT_TYPE)) {
            throw new InvalidResumeException("Only PDF files are allowed");
        }

        // Validate file size (max 5MB)
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidResumeException("File size exceeds 5MB limit");
        }

        // Convert to byte array
        byte[] data = file.getBytes();
        String fileName = file.getOriginalFilename();
        LocalDateTime uploadTime = LocalDateTime.now();

        // Check if resume already exists for this user
        Optional<Resume> existingResume = resumeRepository.findByUserId(userId);

        Resume resume;
        if (existingResume.isPresent()) {
            // Update existing resume
            resume = existingResume.get();
            resume.setFileName(fileName);
            resume.setContentType(contentType);
            resume.setData(data);
            resume.setUploadTime(uploadTime);
        } else {
            // Create new resume
            resume = new Resume(userId, fileName, contentType, data);
        }

        Resume savedResume = resumeRepository.save(resume);

        return ResumeUploadResponse.success(
                savedResume.getResumeId(),
                savedResume.getFileName(),
                savedResume.getContentType(),
                data.length,
                savedResume.getUploadTime()
        );
    }

    /**
     * Check if user has uploaded a resume.
     */
    public boolean hasResume(Long userId) {
        return resumeRepository.existsByUserId(userId);
    }

    /**
     * Get resume for a user.
     */
    public Optional<Resume> getResume(Long userId) {
        return resumeRepository.findByUserId(userId);
    }

    // ===========================================
    // Custom Exceptions
    // ===========================================

    public static class InvalidResumeException extends RuntimeException {
        public InvalidResumeException(String message) {
            super(message);
        }
    }
}
