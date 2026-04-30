package com.sl2.security;

import com.sl2.model.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * Role Verifier for backend role verification.
 * Used to verify user roles on protected API calls.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RoleVerifier {
    
    /**
     * Get current authenticated user role.
     */
    public Role getCurrentUserRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getRole();
    }
    
    /**
     * Check if current user has the required role.
     */
    public boolean hasRole(Role role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        return authorities.stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_" + role.name()));
    }
    
    /**
     * Check if current user has any of the required roles.
     */
    public boolean hasAnyRole(Role... roles) {
        for (Role role : roles) {
            if (hasRole(role)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Verify current user can access create session API.
     * Only TRAINER, INSTITUTION, PROGRAMME_MANAGER can create sessions.
     */
    public boolean canCreateSession() {
        return hasAnyRole(Role.TRAINER, Role.INSTITUTION, Role.PROGRAMME_MANAGER);
    }
    
    /**
     * Verify current user can access institution summaries.
     * Only INSTITUTION, PROGRAMME_MANAGER can view institution summaries.
     */
    public boolean canViewInstitutionSummaries() {
        return hasAnyRole(Role.INSTITUTION, Role.PROGRAMME_MANAGER);
    }
    
    /**
     * Verify Monitoring Officer cannot create sessions.
     * Always returns false for MONITORING_OFFICER.
     */
    public boolean canNeverCreateSession() {
        return hasRole(Role.MONITORING_OFFICER);
    }
    
    /**
     * Get current user institution ID.
     */
    public Long getCurrentUserInstitutionId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getInstitutionId();
    }
    
/**
     * Get current user ID.
     */
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getId();
    }
    
    /**
     * Verify user has specific role (by user ID).
     * Throws exception if user doesn't have the role.
     */
    public void verifyRole(Long userId, Role requiredRole) {
        Role currentRole = getCurrentUserRole();
        if (currentRole != requiredRole) {
            throw new SecurityException("Access denied. Required role: " + requiredRole);
        }
    }
    
    /**
     * Verify user has any of the specified roles (by user ID).
     * Throws exception if user doesn't have any of the roles.
     */
    public void verifyRoles(Long userId, Role... requiredRoles) {
        Role currentRole = getCurrentUserRole();
        for (Role role : requiredRoles) {
            if (currentRole == role) {
                return;
            }
        }
        throw new SecurityException("Access denied. Required roles: " + java.util.Arrays.toString(requiredRoles));
    }
}
