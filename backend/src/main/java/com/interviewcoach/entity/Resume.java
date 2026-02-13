package com.interviewcoach.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Resume Entity
 * 
 * Stores user resume as a BLOB in the database.
 * Each user can have only one resume (replaced on re-upload).
 */
@Entity
@Table(name = "resumes")
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "resume_id")
    private Long resumeId;

    // Reference to the user (not a full FK for simplicity, but unique per user)
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    // Store PDF as binary large object
    @Lob
    @Column(name = "data", nullable = false)
    private byte[] data;

    @Column(name = "upload_time", nullable = false)
    private LocalDateTime uploadTime;

    // ===========================================
    // Constructors
    // ===========================================

    public Resume() {
    }

    public Resume(Long userId, String fileName, String contentType, byte[] data) {
        this.userId = userId;
        this.fileName = fileName;
        this.contentType = contentType;
        this.data = data;
        this.uploadTime = LocalDateTime.now();
    }

    // ===========================================
    // Getters and Setters
    // ===========================================

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }
}
