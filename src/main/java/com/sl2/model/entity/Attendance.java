package com.sl2.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"session_id", "student_id"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;
    
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;
    
    @Column(name = "is_present")
    private Boolean isPresent;
    
    @Column(name = "marked_at")
    private LocalDateTime markedAt;
    
    @Column(name = "marked_by")
    private Long markedBy;
    
    @PrePersist
    protected void onCreate() {
        markedAt = LocalDateTime.now();
    }
}
