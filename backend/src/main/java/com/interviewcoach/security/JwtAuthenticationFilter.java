package com.interviewcoach.security;

import com.interviewcoach.entity.User;
import com.interviewcoach.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;

/**
 * JWT Authentication Filter
 * 
 * This filter intercepts every HTTP request and:
 * 1. Extracts the JWT token from the Authorization header
 * 2. Validates the token
 * 3. Sets the authenticated user in SecurityContext
 * 
 * Extends OncePerRequestFilter to ensure single execution per request.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    private final UserRepository userRepository;
    
    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }
    
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        // Get Authorization header
        final String authHeader = request.getHeader("Authorization");
        
        // Check if header exists and starts with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Extract token (remove "Bearer " prefix)
        final String jwt = authHeader.substring(7);
        
        try {
            // Validate token
            if (jwtService.isAccessTokenValid(jwt)) {
                // Extract user info from token
                String email = jwtService.extractEmail(jwt);
                
                // Only set authentication if context is empty
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Verify user exists in database
                    Optional<User> userOptional = userRepository.findByEmail(email);
                    
                    if (userOptional.isPresent()) {
                        User user = userOptional.get();
                        
                        // Create authentication token
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                user,           // Principal (the authenticated user)
                                null,           // Credentials (null since we're using JWT)
                                new ArrayList<>() // Authorities (empty for now, can add roles later)
                        );
                        
                        // Set request details
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        
                        // Set authentication in context
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }
            }
        } catch (Exception e) {
            // Token is invalid - don't set authentication
            // Log for debugging (remove in production or use proper logging)
            System.err.println("JWT validation failed: " + e.getMessage());
        }
        
        // Continue with filter chain
        filterChain.doFilter(request, response);
    }
}
