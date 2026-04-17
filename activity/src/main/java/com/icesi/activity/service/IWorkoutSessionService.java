package com.icesi.activity.service;

import com.icesi.activity.model.WorkoutSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IWorkoutSessionService {

    // CRUD
    WorkoutSession startSession(Long userId, Long routineId);
    WorkoutSession endSession(Long sessionId);
    WorkoutSession update(Long sessionId, WorkoutSession details);
    Optional<WorkoutSession> findById(Long id);
    List<WorkoutSession> findAll();
    void delete(Long id);

    // Queries
    List<WorkoutSession> findByUser(Long userId);
    List<WorkoutSession> findByUserAndPeriod(Long userId, LocalDate from, LocalDate to);
    List<WorkoutSession> findRecent(Long userId, int limit);
    long countByUser(Long userId);
}