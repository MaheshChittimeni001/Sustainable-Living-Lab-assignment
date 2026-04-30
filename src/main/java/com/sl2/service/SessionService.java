package com.sl2.service;

import com.sl2.dto.SessionRequest;
import com.sl2.model.Role;
import com.sl2.model.entity.Batch;
import com.sl2.model.entity.Session;
import com.sl2.model.entity.User;
import com.sl2.repositories.BatchRepository;
import com.sl2.repositories.SessionRepository;
import com.sl2.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {
    
    private final SessionRepository sessionRepository;
    private final BatchRepository batchRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public Session createSession(SessionRequest request, Long trainerId) {
        User trainer = userRepository.findById(trainerId)
            .orElseThrow(() -> new RuntimeException("Trainer not found"));
        
        if (trainer.getRole() != Role.TRAINER) {
            throw new RuntimeException("Only trainers can create sessions");
        }
        
        Batch batch = batchRepository.findById(request.getBatchId())
            .orElseThrow(() -> new RuntimeException("Batch not found"));
        
        Session session = Session.builder()
            .title(request.getTitle())
            .sessionDate(request.getSessionDate())
            .startTime(request.getStartTime())
            .endTime(request.getEndTime())
            .batch(batch)
            .trainer(trainer)
            .isActive(true)
            .build();
        
        return sessionRepository.save(session);
    }
    
    public List<Session> getSessionsByBatch(Long batchId) {
        return sessionRepository.findByBatchIdAndIsActive(batchId, true);
    }
    
    public List<Session> getSessionsByTrainer(Long trainerId) {
        return sessionRepository.findByTrainerIdAndIsActive(trainerId, true);
    }
    
    public Session getSessionById(Long sessionId) {
        return sessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));
    }
    
    public List<Session> getAllActiveSessions() {
        return sessionRepository.findAll().stream()
            .filter(s -> s.getIsActive() != null && s.getIsActive())
            .toList();
    }
    
    @Transactional
    public Session updateSession(Long sessionId, SessionRequest request, Long userId) {
        Session session = getSessionById(sessionId);
        
        if (!session.getTrainer().getId().equals(userId)) {
            throw new RuntimeException("Only session trainer can update the session");
        }
        
        session.setTitle(request.getTitle());
        session.setSessionDate(request.getSessionDate());
        session.setStartTime(request.getStartTime());
        session.setEndTime(request.getEndTime());
        
        if (request.getBatchId() != null) {
            Batch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new RuntimeException("Batch not found"));
            session.setBatch(batch);
        }
        
        return sessionRepository.save(session);
    }
    
    @Transactional
    public void deactivateSession(Long sessionId, Long userId) {
        Session session = getSessionById(sessionId);
        
        if (!session.getTrainer().getId().equals(userId)) {
            throw new RuntimeException("Only session trainer can deactivate the session");
        }
        
        session.setIsActive(false);
        sessionRepository.save(session);
    }
}
