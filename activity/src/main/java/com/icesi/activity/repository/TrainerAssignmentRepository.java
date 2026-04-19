package com.icesi.activity.repository;

import com.icesi.activity.model.TrainerAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerAssignmentRepository extends JpaRepository<TrainerAssignment, Long> {

    List<TrainerAssignment> findByTrainerId(Long trainerId);

    List<TrainerAssignment> findByUserId(Long userId);

    Optional<TrainerAssignment> findByUserIdAndIsActiveTrue(Long userId);

    List<TrainerAssignment> findByTrainerIdAndIsActiveTrue(Long trainerId);

    boolean existsByTrainerIdAndUserIdAndIsActiveTrue(Long trainerId, Long userId);
}