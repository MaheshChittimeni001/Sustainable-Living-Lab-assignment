package com.sl2.controller;

import com.sl2.dto.ApiResponse;
import com.sl2.model.Role;
import com.sl2.model.entity.Batch;
import com.sl2.model.entity.User;
import com.sl2.repositories.BatchRepository;
import com.sl2.repositories.UserRepository;
import com.sl2.security.RoleVerifier;
import com.sl2.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Batch Controller for batch management.
 * Trainers can create and manage batches.
 */
@Slf4j
@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
public class BatchController {
    
    private final BatchRepository batchRepository;
    private final UserRepository userRepository;
    private final RoleVerifier roleVerifier;
    
    /**
     * Create a new batch.
     * POST /api/batches
     * Role required: TRAINER, INSTITUTION, PROGRAMME_MANAGER
     * Monitoring Officer should NEVER be able to access this.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Batch>> createBatch(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody Map<String, Object> request) {
        
        // BACKEND ROLE VERIFICATION - Critical for security
        if (!roleVerifier.canCreateSession()) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Only Trainers, Institutions, and Programme Managers can create batches"));
        }
        
        if (roleVerifier.canNeverCreateSession()) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Monitoring Officers cannot create batches"));
        }
        
        try {
            String name = request.get("name").toString();
            Long institutionId = userPrincipal.getInstitutionId();
            
            // For trainers, use their institution
            if (userPrincipal.getRole() == Role.TRAINER) {
                institutionId = userPrincipal.getInstitutionId();
            } else if (request.get("institutionId") != null) {
                institutionId = Long.parseLong(request.get("institutionId").toString());
            }
            
            Batch batch = Batch.builder()
                .name(name)
                .institutionId(institutionId)
                .trainerId(userPrincipal.getId())
                .isActive(true)
                .build();
            
            Batch savedBatch = batchRepository.save(batch);
            log.info("Batch created: {} by user: {}", savedBatch.getId(), userPrincipal.getId());
            
            return ResponseEntity.ok(ApiResponse.success("Batch created", savedBatch));
        } catch (Exception e) {
            log.error("Failed to create batch:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * Get all batches for the current institution.
     * GET /api/batches
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Batch>>> getBatches(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        try {
            List<Batch> batches;
            
            if (userPrincipal.getRole() == Role.PROGRAMME_MANAGER) {
                batches = batchRepository.findAll();
            } else if (userPrincipal.getInstitutionId() != null) {
                batches = batchRepository.findByInstitutionId(userPrincipal.getInstitutionId());
            } else if (userPrincipal.getRole() == Role.TRAINER) {
                batches = batchRepository.findByTrainerId(userPrincipal.getId());
            } else {
                batches = List.of();
            }
            
            return ResponseEntity.ok(ApiResponse.success(batches));
        } catch (Exception e) {
            log.error("Failed to get batches:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * Get students in a batch.
     * GET /api/batches/{batchId}/students
     */
    @GetMapping("/{batchId}/students")
    public ResponseEntity<ApiResponse<List<User>>> getBatchStudents(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long batchId) {
        
        try {
            // Verify access
            Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new RuntimeException("Batch not found"));
            
            // Verify user belongs to same institution
            if (userPrincipal.getInstitutionId() != null && 
                !userPrincipal.getInstitutionId().equals(batch.getInstitutionId())) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied"));
            }
            
            List<User> students = userRepository.findByBatchId(batchId);
            return ResponseEntity.ok(ApiResponse.success(students));
        } catch (Exception e) {
            log.error("Failed to get batch students:", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
