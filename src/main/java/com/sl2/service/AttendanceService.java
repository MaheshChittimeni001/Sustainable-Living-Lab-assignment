package com.sl2.service;

import com.sl2.dto.AttendanceRequest;
import com.sl2.model.Role;
import com.sl2.model.entity.Attendance;
import com.sl2.model.entity.Session;
import com.sl2.model.entity.User;
import com.sl2.repositories.AttendanceRepository;
import com.sl2.repositories.SessionRepository;
import com.sl2.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceService {
    
    private final AttendanceRepository attendanceRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public Attendance markAttendance(AttendanceRequest request, Long markedByUserId) {
        Session session = sessionRepository.findById(request.getSessionId())
            .orElseThrow(() -> new RuntimeException("Session not found"));
        
        User student = userRepository.findById(request.getStudentId())
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        if (student.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can have attendance marked");
        }
        
        // Check if trainer has permission to mark attendance for this batch
        User markedBy = userRepository.findById(markedByUserId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Students can mark their own attendance
        boolean isSelfMarking = markedByUserId.equals(student.getId());
        
        // Trainers can mark attendance for their sessions
        boolean isTrainerMarking = markedBy.getRole() == Role.TRAINER && 
            session.getTrainer().getId().equals(markedByUserId);
        
        if (!isSelfMarking && !isTrainerMarking) {
            throw new RuntimeException("You don't have permission to mark this attendance");
        }
        
        Attendance attendance = attendanceRepository
            .findBySessionIdAndStudentId(session.getId(), student.getId())
            .orElse(Attendance.builder()
                .session(session)
                .student(student)
                .build());
        
        attendance.setIsPresent(request.getIsPresent() != null ? request.getIsPresent() : true);
        attendance.setMarkedBy(markedByUserId);
        
        return attendanceRepository.save(attendance);
    }
    
    public List<Attendance> getAttendanceBySession(Long sessionId) {
        return attendanceRepository.findBySessionId(sessionId);
    }
    
    public List<Attendance> getAttendanceByStudent(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }
    
    public Map<String, Object> getAttendanceSummaryByBatch(Long batchId) {
        Long present = attendanceRepository.countPresentByBatchId(batchId);
        Long total = attendanceRepository.countByBatchId(batchId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("batchId", batchId);
        summary.put("present", present);
        summary.put("total", total);
        summary.put("attendance_rate", total > 0 ? (present * 100.0 / total) : 0.0);
        
        return summary;
    }
    
    public Map<String, Object> getAttendanceSummaryByInstitution(Long institutionId) {
        Long present = attendanceRepository.countPresentByInstitutionId(institutionId);
        Long total = attendanceRepository.countByInstitutionId(institutionId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("institutionId", institutionId);
        summary.put("present", present);
        summary.put("total", total);
        summary.put("attendance_rate", total > 0 ? (present * 100.0 / total) : 0.0);
        
        return summary;
    }
    
    public Map<String, Object> getProgrammeWideAttendance() {
        Long present = attendanceRepository.countTotalPresent();
        Long total = attendanceRepository.countTotal();
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("present", present);
        summary.put("total", total);
        summary.put("attendance_rate", total > 0 ? (present * 100.0 / total) : 0.0);
        
        return summary;
    }
}
