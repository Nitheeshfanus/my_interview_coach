package com.interviewcoach.repository;

import com.interviewcoach.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User Repository
 * 
 * This interface handles all database operations for the User entity.
 * By extending JpaRepository, we get many methods for free:
 * - save(), findById(), findAll(), delete(), count(), etc.
 * 
 * JpaRepository<User, Long> means:
 * - User: The entity type we're working with
 * - Long: The type of the primary key (id)
 * 
 * Spring automatically creates the implementation at runtime!
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find a user by their email address
     * 
     * Spring Data JPA creates the query automatically based on method name!
     * findByEmail -> SELECT * FROM users WHERE email = ?
     * 
     * Returns Optional because user might not exist
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if a user with this email already exists
     * 
     * existsByEmail -> SELECT COUNT(*) > 0 FROM users WHERE email = ?
     * 
     * Useful for checking duplicate registrations
     */
    boolean existsByEmail(String email);
}
