package com.interviewcoach.repository;

import com.interviewcoach.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Resume Repository
 * 
 * Data access layer for Resume entity.
 */
@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    /**
     * Find resume by user ID.
     * Each user can have only one resume.
     */
    Optional<Resume> findByUserId(Long userId);

    /**
     * Check if a resume exists for a user.
     */
    boolean existsByUserId(Long userId);

    /**
     * Delete resume by user ID.
     */
    void deleteByUserId(Long userId);
}
