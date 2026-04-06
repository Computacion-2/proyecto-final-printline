package com.icesi.activity.service.impl;

import com.icesi.activity.model.Exercise;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.ExerciseRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.IExerciseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExerciseServiceImpl implements IExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository     userRepository;

    // ── CREATE ────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Exercise create(Exercise exercise, Long createdByUserId) {
        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new RuntimeException("Usuario creador no encontrado"));

        exercise.setCreatedBy(creator);
        exercise.setIsActive(true);

        // Solo ADMIN puede crear ejercicios predefinidos; si viene null se forza a false
        if (exercise.getIsPredefined() == null) {
            exercise.setIsPredefined(false);
        }
        return exerciseRepository.save(exercise);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Exercise update(Long id, Exercise details) {
        Exercise ex = exerciseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejercicio no encontrado"));

        ex.setExerciseName(details.getExerciseName());
        ex.setExerciseType(details.getExerciseType());
        ex.setExerciseDesc(details.getExerciseDesc());
        ex.setEstimatedDuration(details.getEstimatedDuration());
        ex.setDifficultyLevel(details.getDifficultyLevel());
        ex.setVideoUrl(details.getVideoUrl());
        ex.setImageUrl(details.getImageUrl());

        // Solo se actualiza isPredefined si viene explícito
        if (details.getIsPredefined() != null) {
            ex.setIsPredefined(details.getIsPredefined());
        }
        return exerciseRepository.save(ex);
    }

    // ── READ ──────────────────────────────────────────────────────────────────
    @Override
    public Optional<Exercise> findById(Long id) {
        return exerciseRepository.findById(id);
    }

    @Override
    public List<Exercise> findAll() {
        return exerciseRepository.findAll();
    }

    @Override
    public List<Exercise> findActive() {
        return exerciseRepository.findAll().stream()
                .filter(Exercise::getIsActive)
                .collect(Collectors.toList());
    }

    @Override
    public List<Exercise> findPredefined() {
        return exerciseRepository.findByIsPredefinedTrue();
    }

    @Override
    public List<Exercise> findByType(String type) {
        return exerciseRepository.findByExerciseType(type);
    }

    @Override
    public List<Exercise> findByCreator(Long userId) {
        return exerciseRepository.findByCreatedById(userId);
    }

    // ── DELETE (soft) ─────────────────────────────────────────────────────────
    @Override
    @Transactional
    public void delete(Long id) {
        Exercise ex = exerciseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejercicio no encontrado"));
        ex.setIsActive(false);
        exerciseRepository.save(ex);
    }
}