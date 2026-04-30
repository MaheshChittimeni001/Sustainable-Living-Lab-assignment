package com.sl2.repositories;

import com.sl2.model.Role;
import com.sl2.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    List<User> findByRole(Role role);
    
    List<User> findByInstitutionId(Long institutionId);
    
    List<User> findByInstitutionIdAndRole(Long institutionId, Role role);
    
    List<User> findByBatchId(Long batchId);
    
    List<User> findByRoleAndIsActive(Role role, Boolean isActive);
}
