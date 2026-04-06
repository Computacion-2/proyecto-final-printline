package com.icesi.activity.service;

import com.icesi.activity.model.Routine;
import com.icesi.activity.model.RoutineDetail;

import java.util.List;
import java.util.Optional;

public interface IRoutineService {

    // ── CRUD Rutina ──────────────────────────────────────────────────────────
    Routine create(Routine routine, Long ownerUserId);
    Routine update(Long id, Routine details);
    Optional<Routine> findById(Long id);
    List<Routine> findAll();
    void delete(Long id);                          // soft-delete

    // ── QUERIES ───────────────────────────────────────────────────────────────
    List<Routine> findByOwner(Long userId);         // rutinas propias del usuario
    List<Routine> findTemplates();                  // plantillas del entrenador/admin
    List<Routine> findActiveByOwner(Long userId);

    // ── DETAILS (ejercicios dentro de la rutina) ──────────────────────────────
    Routine addExercise(Long routineId, RoutineDetail detail);
    void removeExercise(Long detailId);
    List<RoutineDetail> getDetails(Long routineId);

    // ── ADOPT template ────────────────────────────────────────────────────────
    Routine adoptTemplate(Long templateId, Long userId); // copia plantilla al usuario
}