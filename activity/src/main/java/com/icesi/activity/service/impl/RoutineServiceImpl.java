package com.icesi.activity.service.impl;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.IRoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoutineServiceImpl implements IRoutineService {

    private final RoutineRepository       routineRepository;
    private final RoutineDetailRepository detailRepository;
    private final UserRepository          userRepository;
    private final ExerciseRepository      exerciseRepository;

    // ── CREATE ────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Routine create(Routine routine, Long ownerUserId) {
        User owner = userRepository.findById(ownerUserId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        routine.setOwner(owner);
        routine.setCreatedBy(owner);
        routine.setCreationDate(LocalDateTime.now());
        routine.setIsActive(true);

        if (routine.getStartDate() == null) routine.setStartDate(LocalDate.now());
        if (routine.getIsTemplate() == null) routine.setIsTemplate(false);

        return routineRepository.save(routine);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Routine update(Long id, Routine details) {
        Routine r = routineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rutina no encontrada"));

        r.setRoutineName(details.getRoutineName());
        r.setRoutineDesc(details.getRoutineDesc());
        r.setWeeklyFrequency(details.getWeeklyFrequency());
        r.setStartDate(details.getStartDate());
        r.setEndDate(details.getEndDate());

        if (details.getIsTemplate() != null) r.setIsTemplate(details.getIsTemplate());

        return routineRepository.save(r);
    }

    // ── READ ──────────────────────────────────────────────────────────────────
    @Override
    public Optional<Routine> findById(Long id) {
        return routineRepository.findById(id);
    }

    @Override
    public List<Routine> findAll() {
        return routineRepository.findAll();
    }

    @Override
    public List<Routine> findByOwner(Long userId) {
        return routineRepository.findByOwnerId(userId);
    }

    @Override
    public List<Routine> findActiveByOwner(Long userId) {
        return routineRepository.findByIsTemplateFalseAndOwnerId(userId).stream()
                .filter(Routine::getIsActive)
                .collect(Collectors.toList());
    }

    @Override
    public List<Routine> findTemplates() {
        return routineRepository.findByIsTemplateTrue();
    }

    // ── DELETE (soft) ─────────────────────────────────────────────────────────
    @Override
    @Transactional
    public void delete(Long id) {
        Routine r = routineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rutina no encontrada"));
        r.setIsActive(false);
        routineRepository.save(r);
    }

    // ── DETAILS ───────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Routine addExercise(Long routineId, RoutineDetail detail) {
        Routine r = routineRepository.findById(routineId)
                .orElseThrow(() -> new RuntimeException("Rutina no encontrada"));

        Exercise ex = exerciseRepository.findById(detail.getExercise().getId())
                .orElseThrow(() -> new RuntimeException("Ejercicio no encontrado"));

        detail.setRoutine(r);
        detail.setExercise(ex);

        // orderNumber auto si no viene
        if (detail.getOrderNumber() == null) {
            int next = detailRepository.findByRoutineId(routineId).size() + 1;
            detail.setOrderNumber(next);
        }
        // weekDay default
        if (detail.getWeekDay() == null || detail.getWeekDay().isBlank()) {
            detail.setWeekDay("LUNES");
        }

        detailRepository.save(detail);
        return r;
    }

    @Override
    @Transactional
    public void removeExercise(Long detailId) {
        detailRepository.deleteById(detailId);
    }

    @Override
    public List<RoutineDetail> getDetails(Long routineId) {
        return detailRepository.findByRoutineId(routineId);
    }

    // ── ADOPT TEMPLATE ────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Routine adoptTemplate(Long templateId, Long userId) {
        Routine template = routineRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Plantilla no encontrada"));
        if (!template.getIsTemplate()) {
            throw new RuntimeException("La rutina seleccionada no es una plantilla");
        }

        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Crear copia
        Routine copy = new Routine();
        copy.setRoutineName(template.getRoutineName() + " (copia)");
        copy.setRoutineDesc(template.getRoutineDesc());
        copy.setOwner(owner);
        copy.setCreatedBy(template.getCreatedBy());
        copy.setCreationDate(LocalDateTime.now());
        copy.setStartDate(LocalDate.now());
        copy.setIsTemplate(false);
        copy.setIsActive(true);
        copy.setWeeklyFrequency(template.getWeeklyFrequency());
        Routine saved = routineRepository.save(copy);

        // Copiar detalles
        for (RoutineDetail d : detailRepository.findByRoutineId(templateId)) {
            RoutineDetail newD = new RoutineDetail();
            newD.setRoutine(saved);
            newD.setExercise(d.getExercise());
            newD.setOrderNumber(d.getOrderNumber());
            newD.setRepetitions(d.getRepetitions());
            newD.setSetsNumber(d.getSetsNumber());
            newD.setWeekDay(d.getWeekDay());
            newD.setRestSeconds(d.getRestSeconds());
            newD.setWeightValue(d.getWeightValue());
            newD.setNotesText(d.getNotesText());
            detailRepository.save(newD);
        }
        return saved;
    }
}