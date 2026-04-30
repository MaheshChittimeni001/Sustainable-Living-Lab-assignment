package com.sl2.repositories;

import com.sl2.model.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    List<Attendance> findBySessionId(Long sessionId);
    
    List<Attendance> findByStudentId(Long studentId);
    
    Optional<Attendance> findBySessionIdAndStudentId(Long sessionId, Long studentId);
    
    @Query("SELECT a FROM Attendance a WHERE a.session.id = :sessionId AND a.isPresent = true")
    List<Attendance> findPresentBySessionId(Long sessionId);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.session.batch.id = :batchId AND a.isPresent = true")
    Long countPresentByBatchId(Long batchId);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.session.batch.id = :batchId")
    Long countByBatchId(Long batchId);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.session.batch.institution.id = :institutionId AND a.isPresent = true")
    Long countPresentByInstitutionId(Long institutionId);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.session.batch.institution.id = :institutionId")
    Long countByInstitutionId(Long institutionId);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.isPresent = true")
    Long countTotalPresent();
    
    @Query("SELECT COUNT(a) FROM Attendance a")
    Long countTotal();
}
