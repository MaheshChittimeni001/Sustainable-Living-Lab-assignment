package com.sl2.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Batch entity representing a group of students under a trainer.
 * Created by trainers to organize students.
 */
@Entity
@Table(name = "batches", indexes = {
    @Index(name = "idx_batch_name", columnList = "name"),
    @Index(name = "idx_institution_id", columnList = "institution_id"),
    @Index(name = "idx_trainer_id", columnList = "trainer_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Batch {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "institution_id", nullable = false)
    private Long institutionId;
    
    @Column(name = "trainer_id", nullable = false)
    private Long trainerId;
    
    @Column(name = "trainer_name")
    private String trainerName;
    
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "max_students")
    @Builder.Default
    private Integer maxStudents = 50;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
