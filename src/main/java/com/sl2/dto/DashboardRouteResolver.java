package com.sl2.dto;

import com.sl2.model.Role;
import org.springframework.stereotype.Component;

/**
 * Resolves dashboard URLs based on user role.
 * Maps each role to their appropriate dashboard.
 */
@Component
public class DashboardRouteResolver {
    
    /**
     * Get the dashboard URL for a given role.
     */
    public String getDashboardUrl(Role role) {
        return switch (role) {
            case STUDENT -> "/dashboard/student";
            case TRAINER -> "/dashboard/trainer";
            case INSTITUTION -> "/dashboard/institution";
            case PROGRAMME_MANAGER -> "/dashboard/programme-manager";
            case MONITORING_OFFICER -> "/dashboard/monitoring-officer";
        };
    }
    
    /**
     * Check if user can access a specific route based on their role.
     */
    public boolean canAccessRoute(Role userRole, String requestedRoute) {
        String expectedDashboard = getDashboardUrl(userRole);
        
        return switch (userRole) {
            // Monitoring Officer should never see Create Session button
            case MONITORING_OFFICER -> 
                requestedRoute.startsWith("/dashboard/monitoring-officer") || 
                requestedRoute.startsWith("/api/monitoring");
            
            // Student should never see institution-level summaries
            case STUDENT -> 
                requestedRoute.startsWith("/dashboard/student") ||
                requestedRoute.startsWith("/api/students");
            
            // Trainer can access trainer dashboard and manage batches
            case TRAINER -> 
                requestedRoute.startsWith("/dashboard/trainer") ||
                requestedRoute.startsWith("/api/trainers") ||
                requestedRoute.startsWith("/api/batches");
            
            // Institution can access all institution data
            case INSTITUTION -> 
                requestedRoute.startsWith("/dashboard/institution") ||
                requestedRoute.startsWith("/api/institutions");
            
            // Programme Manager has full access
            case PROGRAMME_MANAGER -> true;
        };
    }
}
