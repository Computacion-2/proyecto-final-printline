package com.icesi.activity.service;

import com.icesi.activity.model.Exercise;
import java.util.List;
import java.util.Optional;

public interface IExerciseService {

    // ── CRUD ──────────────────────────────────────────────────────────────────
    Exercise create(Exercise exercise, Long createdByUserId);
    Exercise update(Long id, Exercise details);
    Optional<Exercise> findById(Long id);
    List<Exercise> findAll();
    void delete(Long id);            // soft-delete (isActive = false)

    // ── QUERIES ───────────────────────────────────────────────────────────────
    List<Exercise> findPredefined();
    List<Exercise> findByType(String type);
    List<Exercise> findByCreator(Long userId);
    List<Exercise> findActive();
}