package com.icesi.activity.service.impl;

import com.icesi.activity.model.Routine;
import com.icesi.activity.model.User;
import com.icesi.activity.model.WorkoutSession;
import com.icesi.activity.repository.RoutineRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.WorkoutSessionRepository;
import com.icesi.activity.service.IWorkoutSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkoutSessionServiceImpl implements IWorkoutSessionService {

    private final WorkoutSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final RoutineRepository routineRepository;

    @Override
    @Transactional
    public WorkoutSession startSession(Long userId, Long routineId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        WorkoutSession session = new WorkoutSession();
        session.setUser(user);
        session.setSessionDate(LocalDate.now());
        session.setStartTime(LocalDateTime.now());
        session.setProgresses(new ArrayList<>());

        if (routineId != null) {
            Routine routine = routineRepository.findById(routineId)
                    .orElseThrow(() -> new RuntimeException("Rutina no encontrada"));
            session.setRoutine(routine);
        }

        return sessionRepository.save(session);
    }

    @Override
    @Transactional
    public WorkoutSession endSession(Long sessionId) {
        WorkoutSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Sesión no encontrada"));

        if (session.getEndTime() != null) {
            throw new RuntimeException("La sesión ya fue finalizada");
        }

        session.setEndTime(LocalDateTime.now());
        return sessionRepository.save(session);
    }

    @Override
    @Transactional
    public WorkoutSession update(Long sessionId, WorkoutSession details) {
        WorkoutSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Sesión no encontrada"));

        if (details.getNotesText() != null) session.setNotesText(details.getNotesText());
        if (details.getSessionDate() != null) session.setSessionDate(details.getSessionDate());
        if (details.getEndTime() != null)  session.setEndTime(details.getEndTime());
        return sessionRepository.save(session);
    }

    @Override
    public Optional<WorkoutSession> findById(Long id) {
        return sessionRepository.findById(id);
    }

    @Override
    public List<WorkoutSession> findAll() {
        return sessionRepository.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!sessionRepository.existsById(id)) {
            throw new RuntimeException("Sesión no encontrada");
        }
        sessionRepository.deleteById(id);
    }

    @Override
    public List<WorkoutSession> findByUser(Long userId) {
        return sessionRepository.findByUserIdOrderBySessionDateDesc(userId);
    }

    @Override
    public List<WorkoutSession> findByUserAndPeriod(Long userId, LocalDate from, LocalDate to) {
        return sessionRepository.findByUserIdAndSessionDateBetweenOrderBySessionDateDesc(userId, from, to);
    }

    @Override
    public List<WorkoutSession> findRecent(Long userId, int limit) {
        return sessionRepository.findLatestByUserId(userId, PageRequest.of(0, limit));
    }

    @Override
    public long countByUser(Long userId) {
        return sessionRepository.countByUserId(userId);
    }
}