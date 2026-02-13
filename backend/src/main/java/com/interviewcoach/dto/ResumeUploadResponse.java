package com.interviewcoach.dto;

import java.time.LocalDateTime;

/**
 * Resume Upload Response DTO
 * 
 * Returns resume metadata after successful upload.
 */
public class ResumeUploadResponse {

    private Long resumeId;
    private String fileName;
    private String contentType;
    private long fileSize;
    private LocalDateTime uploadTime;
    private String message;

    public ResumeUploadResponse() {
    }

    public ResumeUploadResponse(Long resumeId, String fileName, String contentType, 
                                 long fileSize, LocalDateTime uploadTime, String message) {
        this.resumeId = resumeId;
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.uploadTime = uploadTime;
        this.message = message;
    }

    // Static factory for success response
    public static ResumeUploadResponse success(Long resumeId, String fileName, 
                                                String contentType, long fileSize, 
                                                LocalDateTime uploadTime) {
        return new ResumeUploadResponse(resumeId, fileName, contentType, fileSize, 
                                         uploadTime, "Resume uploaded successfully");
    }

    // Getters and Setters

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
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

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
