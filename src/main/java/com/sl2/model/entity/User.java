package com.sl2.model.entity;

import com.sl2.model.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * User entity representing all users in the SL2 system.
 * Each user has a role that determines their access level.
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_email", columnList = "email"),
    @Index(name = "idx_role", columnList = "role"),
    @Index(name = "idx_institution_id", columnList = "institution_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
    
    /**
     * Institution ID - For TRAINER, INSTITUTION, STUDENT users who belong to an institution
     * null for PROGRAMME_MANAGER and MONITORING_OFFICER
     */
    @Column(name = "institution_id")
    private Long institutionId;
    
    /**
     * Batch ID - For STUDENT users assigned to a specific batch
     * null for other roles
     */
    @Column(name = "batch_id")
    private Long batchId;
    
    /**
     * Whether the user's email is verified
     */
    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;
    
    /**
     * Whether the user is active (can log in)
     */
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
