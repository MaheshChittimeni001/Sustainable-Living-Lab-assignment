package com.sl2.controller;

import com.sl2.dto.ApiResponse;
import com.sl2.model.Role;
import com.sl2.model.entity.User;
import com.sl2.repositories.UserRepository;
import com.sl2.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Dashboard Controller for role-based dashboard routing.
 * Each role is routed to their appropriate dashboard.
 */
@Slf4j
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final UserRepository userRepository;
    
    /**
     * Get current user's dashboard data.
     * GET /api/dashboard
     */
    @GetMapping
    public ResponseEntity<ApiResponse<DashboardData>> getDashboard(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = userRepository.findById(userPrincipal.getId())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        DashboardData dashboardData = DashboardData.builder()
            .userId(user.getId())
            .email(user.getEmail())
            .name(user.getName())
            .role(user.getRole())
            .institutionId(user.getInstitutionId())
            .batchId(user.getBatchId())
            .build();
        
        return ResponseEntity.ok(ApiResponse.success(dashboardData));
    }
    
    /**
     * Get dashboard for Student.
     * GET /api/dashboard/student
     */
    @GetMapping("/student")
    public ResponseEntity<ApiResponse<DashboardData>> getStudentDashboard(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Access denied. This dashboard is for Students only."));
        }
        
        return getDashboard(userPrincipal);
    }
    
    /**
     * Get dashboard for Trainer.
     * GET /api/dashboard/trainer
     */
    @GetMapping("/trainer")
    public ResponseEntity<ApiResponse<DashboardData>> getTrainerDashboard(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal.getRole() != Role.TRAINER) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Access denied. This dashboard is for Trainers only."));
        }
        
        return getDashboard(userPrincipal);
    }
    
    /**
     * Get dashboard for Institution.
     * GET /api/dashboard/institution
     */
    @GetMapping("/institution")
    public ResponseEntity<ApiResponse<DashboardData>> getInstitutionDashboard(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal.getRole() != Role.INSTITUTION) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Access denied. This dashboard is for Institutions only."));
        }
        
        return getDashboard(userPrincipal);
    }
    
    /**
     * Get dashboard for Programme Manager.
     * GET /api/dashboard/programme-manager
     */
    @GetMapping("/programme-manager")
    public ResponseEntity<ApiResponse<DashboardData>> getProgrammeManagerDashboard(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal.getRole() != Role.PROGRAMME_MANAGER) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Access denied. This dashboard is for Programme Managers only."));
        }
        
        return getDashboard(userPrincipal);
    }
    
    /**
     * Get dashboard for Monitoring Officer.
     * GET /api/dashboard/monitoring-officer
     */
    @GetMapping("/monitoring-officer")
    public ResponseEntity<ApiResponse<DashboardData>> getMonitoringOfficerDashboard(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal.getRole() != Role.MONITORING_OFFICER) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Access denied. This dashboard is for Monitoring Officers only."));
        }
        
        return getDashboard(userPrincipal);
    }
    
    /**
     * Inner class for dashboard data.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    public static class DashboardData {
        private Long userId;
        private String email;
        private String name;
        private Role role;
        private Long institutionId;
        private Long batchId;
    }
}
