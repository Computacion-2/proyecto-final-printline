package com.icesi.activity.repository;

import com.icesi.activity.model.RoutineDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoutineDetailRepository extends JpaRepository<RoutineDetail, Long> {

    List<RoutineDetail> findByRoutineId(Long routineId);

    List<RoutineDetail> findByExerciseId(Long exerciseId);
}