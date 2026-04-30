package com.sl2.repositories;

import com.sl2.model.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {
    
    List<Batch> findByInstitutionId(Long institutionId);
    
    List<Batch> findByTrainerId(Long trainerId);
    
    Optional<Batch> findByIdAndTrainerId(Long id, Long trainerId);
    
    List<Batch> findByIsActive(Boolean isActive);
    
    boolean existsByNameAndInstitutionId(String name, Long institutionId);
}
