package com.sl2.repositories;

import com.sl2.model.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    
    List<Session> findByBatchId(Long batchId);
    
    List<Session> findByTrainerId(Long trainerId);
    
    List<Session> findByBatchIdAndIsActive(Long batchId, Boolean isActive);
    
    List<Session> findByTrainerIdAndIsActive(Long trainerId, Boolean isActive);
}
