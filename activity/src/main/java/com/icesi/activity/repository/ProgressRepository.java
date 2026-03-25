package com.icesi.activity.repository;

import com.icesi.activity.model.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProgressRepository extends JpaRepository<Progress, Long> {

    List<Progress> findByUserId(Long userId);

    List<Progress> findByWorkoutSessionId(Long workoutSessionId);

    List<Progress> findByUserIdAndWorkoutSessionSessionDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
}