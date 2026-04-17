package com.icesi.activity.service;

import com.icesi.activity.model.Progress;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface IProgressService {

    // CRUD
    Progress record(Progress progress, Long userId, Long exerciseId, Long sessionId);
    Progress update(Long id, Progress details);
    Optional<Progress> findById(Long id);
    List<Progress> findAll();
    void delete(Long id);

    // Queries
    List<Progress> findByUser(Long userId);
    List<Progress> findBySession(Long sessionId);
    List<Progress> findByUserAndPeriod(Long userId, LocalDate from, LocalDate to);
    List<Progress> findByUserAndExercise(Long userId, Long exerciseId);
    List<Progress> findCompletedByUser(Long userId);

    // Stats
    Map<String, Object> getStatsByUser(Long userId);
    Map<String, Object> getWeeklyStats(Long userId);
    Double avgEffortLevel(Long userId);
}