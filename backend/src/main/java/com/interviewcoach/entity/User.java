package com.interviewcoach.entity;

import jakarta.persistence.*;

/**
 * User Entity
 * 
 * This class represents the 'users' table in our database.
 * Each instance of this class = one row in the table.
 * 
 * JPA Annotations explained:
 * - @Entity: Marks this class as a database entity
 * - @Table: Specifies the table name
 * - @Id: Marks the primary key field
 * - @GeneratedValue: Auto-generates the ID value
 * - @Column: Configures column properties
 */
@Entity
@Table(name = "users")
public class User {
    
    // Primary key - auto-incremented
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // User's full name - required field
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    // Email - must be unique (no duplicate accounts)
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    
    // Password - stored as plain text for demo
    // TODO: In production, use BCrypt or similar encryption!
    @Column(name = "password", nullable = false)
    private String password;
    
    // ===========================================
    // Constructors
    // ===========================================
    
    /**
     * Default constructor - required by JPA
     */
    public User() {
    }
    
    /**
     * Constructor with all fields (except ID which is auto-generated)
     */
    public User(String fullName, String email, String password) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }
    
    // ===========================================
    // Getters and Setters
    // ===========================================
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    // ===========================================
    // toString - helpful for debugging
    // ===========================================
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                // Don't print password in logs for security
                ", password='[PROTECTED]'" +
                '}';
    }
}
