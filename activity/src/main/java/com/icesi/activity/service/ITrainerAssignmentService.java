package com.icesi.activity.service;

import com.icesi.activity.model.TrainerAssignment;

import java.util.List;
import java.util.Optional;

public interface ITrainerAssignmentService {
    TrainerAssignment assign(Long trainerId, Long userId, String notes);
    TrainerAssignment update(Long id, String notes);
    void unassign(Long assignmentId);
    Optional<TrainerAssignment> findById(Long id);
    List<TrainerAssignment> findAll();

    List<TrainerAssignment> findByTrainer(Long trainerId);
    List<TrainerAssignment> findActiveByTrainer(Long trainerId);
    List<TrainerAssignment> findByUser(Long userId);
    Optional<TrainerAssignment> findActiveByUser(Long userId);

    boolean isAssigned(Long trainerId, Long userId);
}
