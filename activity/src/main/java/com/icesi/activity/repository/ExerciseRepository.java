package com.icesi.activity.repository;

import com.icesi.activity.model.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    List<Exercise> findByIsPredefinedTrue();

    List<Exercise> findByCreatedById(Long userId);

    List<Exercise> findByExerciseType(String exerciseType);
}