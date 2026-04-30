package com.sl2.service;

import com.sl2.dto.AuthResponse;
import com.sl2.dto.LoginRequest;
import com.sl2.dto.SignupRequest;
import com.sl2.model.Role;
import com.sl2.model.entity.User;
import com.sl2.repositories.UserRepository;
import com.sl2.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service for user signup and login.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final com.sl2.security.JwtTokenProvider jwtTokenProvider;
    private final com.sl2.dto.DashboardRouteResolver dashboardRouteResolver;
    
    /**
     * Sign up a new user with role selection.
     */
    @Transactional
    public AuthResponse signup(SignupRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Validate role-based requirements
        validateSignupRequest(request);
        
        // Create user entity
        User user = User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .name(request.getName())
            .role(request.getRole())
            .isActive(true)
            .isVerified(false)
            .build();
        
        // Set institution ID based on role
        if (request.getRole() == Role.TRAINER || request.getRole() == Role.INSTITUTION) {
            user.setInstitutionId(request.getInstitutionId());
        }
        
        // Handle student signup with invite token
        if (request.getRole() == Role.STUDENT && request.getInviteToken() != null) {
            handleStudentSignupWithInvite(user, request.getInviteToken());
        } else if (request.getRole() == Role.STUDENT && request.getBatchId() != null) {
            // Assign to batch if provided
            user.setBatchId(request.getBatchId());
        }
        
        // Save user
        User savedUser = userRepository.save(user);
        log.info("New user signed up: {} with role: {}", savedUser.getEmail(), savedUser.getRole());
        
        // Generate JWT token
        UserPrincipal userPrincipal = UserPrincipal.create(savedUser);
        String token = jwtTokenProvider.generateTokenFromUserDetails(userPrincipal);
        
        // Get dashboard URL
        String dashboardUrl = dashboardRouteResolver.getDashboardUrl(savedUser.getRole());
        
        return AuthResponse.create(token, savedUser, dashboardUrl);
    }
    
    /**
     * Login and generate JWT token.
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        // Generate token
        String token = jwtTokenProvider.generateTokenFromUserDetails(userPrincipal);
        
        // Get user from database to get full details
        User user = userRepository.findByEmail(userPrincipal.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Get dashboard URL
        String dashboardUrl = dashboardRouteResolver.getDashboardUrl(user.getRole());
        
        return AuthResponse.create(token, user, dashboardUrl);
    }
    
    /**
     * Validate signup request based on role.
     */
    private void validateSignupRequest(SignupRequest request) {
        // Programme Manager and Monitoring Officer should not have institution ID
        if (request.getRole() == Role.PROGRAMME_MANAGER || request.getRole() == Role.MONITORING_OFFICER) {
            if (request.getInstitutionId() != null) {
                throw new RuntimeException(request.getRole() + " should not have an institution ID");
            }
        }
        
        // Trainer and Institution require institution ID
        if (request.getRole() == Role.TRAINER || request.getRole() == Role.INSTITUTION) {
            if (request.getInstitutionId() == null) {
                throw new RuntimeException(request.getRole() + " requires an institution ID");
            }
        }
    }
    
    /**
     * Handle student signup with invite token.
     */
    private void handleStudentSignupWithInvite(User user, String inviteToken) {
        // This will be handled by InviteService
        // For now, we'll need to inject InviteService or handle this differently
        log.info("Processing student signup with invite token");
    }
}
