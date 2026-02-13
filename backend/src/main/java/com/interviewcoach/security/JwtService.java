package com.interviewcoach.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT Service
 * 
 * Handles all JWT operations:
 * - Generate access tokens
 * - Generate refresh tokens
 * - Validate tokens
 * - Extract claims (userId, email, etc.)
 */
@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.refresh-secret}")
    private String jwtRefreshSecret;
    
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;
    
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;
    
    /**
     * Generate access token for a user
     * 
     * @param userId User's ID
     * @param email User's email
     * @return JWT access token
     */
    public String generateAccessToken(Long userId, String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);
        claims.put("type", "access");
        
        return buildToken(claims, email, accessTokenExpiration, getSigningKey(jwtSecret));
    }
    
    /**
     * Generate refresh token for a user
     * 
     * @param userId User's ID
     * @param email User's email
     * @return JWT refresh token
     */
    public String generateRefreshToken(Long userId, String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);
        claims.put("type", "refresh");
        
        return buildToken(claims, email, refreshTokenExpiration, getSigningKey(jwtRefreshSecret));
    }
    
    /**
     * Build a JWT token with claims
     */
    private String buildToken(Map<String, Object> claims, String subject, long expiration, SecretKey key) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }
    
    /**
     * Extract email from access token
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject, jwtSecret);
    }
    
    /**
     * Extract email from refresh token
     */
    public String extractEmailFromRefreshToken(String token) {
        return extractClaim(token, Claims::getSubject, jwtRefreshSecret);
    }
    
    /**
     * Extract userId from access token
     */
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class), jwtSecret);
    }
    
    /**
     * Extract userId from refresh token
     */
    public Long extractUserIdFromRefreshToken(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class), jwtRefreshSecret);
    }
    
    /**
     * Generic method to extract any claim from token
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver, String secret) {
        final Claims claims = extractAllClaims(token, secret);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extract all claims from token
     */
    private Claims extractAllClaims(String token, String secret) {
        return Jwts.parser()
                .verifyWith(getSigningKey(secret))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    /**
     * Validate access token
     * 
     * @param token JWT token
     * @param email Expected email
     * @return true if valid
     */
    public boolean isAccessTokenValid(String token, String email) {
        try {
            final String tokenEmail = extractEmail(token);
            return tokenEmail.equals(email) && !isTokenExpired(token, jwtSecret);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Validate access token (without email check)
     * 
     * @param token JWT token
     * @return true if valid
     */
    public boolean isAccessTokenValid(String token) {
        try {
            extractAllClaims(token, jwtSecret);
            return !isTokenExpired(token, jwtSecret);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Validate refresh token
     * 
     * @param token JWT refresh token
     * @return true if valid
     */
    public boolean isRefreshTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token, jwtRefreshSecret);
            String type = claims.get("type", String.class);
            return "refresh".equals(type) && !isTokenExpired(token, jwtRefreshSecret);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Check if token is expired
     */
    private boolean isTokenExpired(String token, String secret) {
        return extractExpiration(token, secret).before(new Date());
    }
    
    /**
     * Extract expiration date from token
     */
    private Date extractExpiration(String token, String secret) {
        return extractClaim(token, Claims::getExpiration, secret);
    }
    
    /**
     * Get signing key from secret
     */
    private SecretKey getSigningKey(String secret) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
