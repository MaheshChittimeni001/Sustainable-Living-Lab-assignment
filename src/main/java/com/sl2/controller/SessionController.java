package com.sl2.controller;

import com.sl2.dto.*;
import com.sl2.model.Role;
import com.sl2.model.entity.Session;
import com.sl2.model.entity.User;
import com.sl2.repositories.UserRepository;
import com.sl2.security.RoleVerifier;
import com.sl2.security.UserPrincipal;
import com.sl2.service.AttendanceService;
import com.sl2.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {
    
    private final SessionService sessionService;
    private final AttendanceService attendanceService;
    private final UserRepository userRepository;
    private final RoleVerifier roleVerifier;
    
    // Create a new session (Trainer only)
    @PostMapping
    public ResponseEntity<ApiResponse<Session>> createSession(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody SessionRequest request) {
        
        roleVerifier.verifyRole(userPrincipal.getId(), Role.TRAINER);
        
        try {
            Session session = sessionService.createSession(request, userPrincipal.getId());
            return ResponseEntity.ok(ApiResponse.success("Session created", session));
        } catch (Exception e) {
            log.error("Create session failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Get sessions for student's batch (Student)
    @GetMapping("/my-sessions")
    public ResponseEntity<ApiResponse<List<Session>>> getMySessions(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        roleVerifier.verifyRole(userPrincipal.getId(), Role.STUDENT);
        
        try {
            User user = userRepository.findById(userPrincipal.getId()).orElseThrow();
            List<Session> sessions = sessionService.getSessionsByBatch(user.getBatchId());
            return ResponseEntity.ok(ApiResponse.success(sessions));
        } catch (Exception e) {
            log.error("Get my sessions failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Get sessions by trainer (Trainer)
    @GetMapping("/trainer")
    public ResponseEntity<ApiResponse<List<Session>>> getTrainerSessions(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        roleVerifier.verifyRole(userPrincipal.getId(), Role.TRAINER);
        
        try {
            List<Session> sessions = sessionService.getSessionsByTrainer(userPrincipal.getId());
            return ResponseEntity.ok(ApiResponse.success(sessions));
        } catch (Exception e) {
            log.error("Get trainer sessions failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Mark attendance (Student or Trainer)
    @PostMapping("/attendance")
    public ResponseEntity<ApiResponse<Void>> markAttendance(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody AttendanceRequest request) {
        
        roleVerifier.verifyRoles(userPrincipal.getId(), Role.STUDENT, Role.TRAINER);
        
        try {
            attendanceService.markAttendance(request, userPrincipal.getId());
            return ResponseEntity.ok(ApiResponse.success("Attendance marked", null));
        } catch (Exception e) {
            log.error("Mark attendance failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Get attendance for a session (Trainer)
    @GetMapping("/{sessionId}/attendance")
    public ResponseEntity<ApiResponse<List>> getSessionAttendance(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long sessionId) {
        
        roleVerifier.verifyRole(userPrincipal.getId(), Role.TRAINER);
        
        try {
            List attendance = attendanceService.getAttendanceBySession(sessionId);
            return ResponseEntity.ok(ApiResponse.success(attendance));
        } catch (Exception e) {
            log.error("Get session attendance failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Get attendance summary by batch (Institution/PM)
    @GetMapping("/batch/{batchId}/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBatchAttendanceSummary(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long batchId) {
        
        roleVerifier.verifyRoles(userPrincipal.getId(), Role.INSTITUTION, Role.PROGRAMME_MANAGER);
        
        try {
            Map<String, Object> summary = attendanceService.getAttendanceSummaryByBatch(batchId);
            return ResponseEntity.ok(ApiResponse.success(summary));
        } catch (Exception e) {
            log.error("Get batch summary failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Get attendance summary by institution (Institution/PM)
    @GetMapping("/institution/{institutionId}/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInstitutionAttendanceSummary(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long institutionId) {
        
        roleVerifier.verifyRoles(userPrincipal.getId(), Role.INSTITUTION, Role.PROGRAMME_MANAGER);
        
        try {
            Map<String, Object> summary = attendanceService.getAttendanceSummaryByInstitution(institutionId);
            return ResponseEntity.ok(ApiResponse.success(summary));
        } catch (Exception e) {
            log.error("Get institution summary failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Get programme-wide attendance (PM/Monitoring Officer)
    @GetMapping("/programme/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProgrammeAttendanceSummary(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        roleVerifier.verifyRoles(userPrincipal.getId(), Role.PROGRAMME_MANAGER, Role.MONITORING_OFFICER);
        
        try {
            Map<String, Object> summary = attendanceService.getProgrammeWideAttendance();
            return ResponseEntity.ok(ApiResponse.success(summary));
        } catch (Exception e) {
            log.error("Get programme summary failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Update session (Trainer only)
    @PutMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<Session>> updateSession(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long sessionId,
            @Valid @RequestBody SessionRequest request) {
        
        roleVerifier.verifyRole(userPrincipal.getId(), Role.TRAINER);
        
        try {
            Session session = sessionService.updateSession(sessionId, request, userPrincipal.getId());
            return ResponseEntity.ok(ApiResponse.success("Session updated", session));
        } catch (Exception e) {
            log.error("Update session failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Deactivate session (Trainer only)
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deactivateSession(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long sessionId) {
        
        roleVerifier.verifyRole(userPrincipal.getId(), Role.TRAINER);
        
        try {
            sessionService.deactivateSession(sessionId, userPrincipal.getId());
            return ResponseEntity.ok(ApiResponse.success("Session deactivated", null));
        } catch (Exception e) {
            log.error("Deactivate session failed:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
