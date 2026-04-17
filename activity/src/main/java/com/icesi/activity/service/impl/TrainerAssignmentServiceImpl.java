package com.icesi.activity.service.impl;

import com.icesi.activity.model.TrainerAssignment;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.TrainerAssignmentRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.ITrainerAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrainerAssignmentServiceImpl implements ITrainerAssignmentService {

    private final TrainerAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public TrainerAssignment assign(Long trainerId, Long userId, String notes) {
        User trainer = userRepository.findById(trainerId)
                .orElseThrow(() -> new RuntimeException("Entrenador no encontrado"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Guard: trainer must have TRAINER role
        boolean isTrainer = trainer.getUserRoles().stream()
                .anyMatch(ur -> ur.getIsActive() &&
                        ur.getRole().getName().equals("TRAINER"));
        if (!isTrainer) {
            throw new RuntimeException("El usuario especificado no tiene rol de entrenador");
        }

        // Guard: user cannot already have an active trainer
        assignmentRepository.findByUserIdAndIsActiveTrue(userId).ifPresent(a -> {
            throw new RuntimeException("El usuario ya tiene un entrenador activo asignado");
        });

        TrainerAssignment ta = new TrainerAssignment();
        ta.setTrainer(trainer);
        ta.setUser(user);
        ta.setAssignmentDate(LocalDateTime.now());
        ta.setIsActive(true);
        ta.setNotesText(notes);

        return assignmentRepository.save(ta);
    }

    @Override
    @Transactional
    public TrainerAssignment update(Long id, String notes) {
        TrainerAssignment ta = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));
        ta.setNotesText(notes);
        return assignmentRepository.save(ta);
    }

    @Override
    @Transactional
    public void unassign(Long assignmentId) {
        TrainerAssignment ta = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));
        ta.setIsActive(false);
        ta.setEndDate(LocalDateTime.now());
        assignmentRepository.save(ta);
    }

    @Override
    public Optional<TrainerAssignment> findById(Long id) {
        return assignmentRepository.findById(id);
    }

    @Override
    public List<TrainerAssignment> findAll() {
        return assignmentRepository.findAll();
    }

    @Override
    public List<TrainerAssignment> findByTrainer(Long trainerId) {
        return assignmentRepository.findByTrainerId(trainerId);
    }

    @Override
    public List<TrainerAssignment> findActiveByTrainer(Long trainerId) {
        return assignmentRepository.findByTrainerIdAndIsActiveTrue(trainerId);
    }

    @Override
    public List<TrainerAssignment> findByUser(Long userId) {
        return assignmentRepository.findByUserId(userId);
    }

    @Override
    public Optional<TrainerAssignment> findActiveByUser(Long userId) {
        return assignmentRepository.findByUserIdAndIsActiveTrue(userId);
    }

    @Override
    public boolean isAssigned(Long trainerId, Long userId) {
        return assignmentRepository.existsByTrainerIdAndUserIdAndIsActiveTrue(trainerId, userId);
    }
}
