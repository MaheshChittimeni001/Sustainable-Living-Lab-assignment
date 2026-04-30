package com.sl2.repositories;

import com.sl2.model.entity.InviteLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InviteLinkRepository extends JpaRepository<InviteLink, Long> {
    
    Optional<InviteLink> findByToken(String token);
    
    Optional<InviteLink> findByTokenAndIsActive(String token, Boolean isActive);
    
    List<InviteLink> findByBatchId(Long batchId);
    
    List<InviteLink> findByTrainerId(Long trainerId);
    
    List<InviteLink> findByInstitutionId(Long institutionId);
    
    boolean existsByTokenAndIsActive(String token, Boolean isActive);
}
