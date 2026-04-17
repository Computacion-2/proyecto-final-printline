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

    List<Progress> findByUserIdOrderByIdDesc(Long userId);

    List<Progress> findByWorkoutSessionId(Long workoutSessionId);

    List<Progress> findByUserIdAndWorkoutSessionSessionDateBetween(
            Long userId, LocalDate startDate, LocalDate endDate);

    List<Progress> findByUserIdAndExerciseId(Long userId, Long exerciseId);

    List<Progress> findByUserIdAndIsCompletedTrue(Long userId);

    long countByUserIdAndIsCompletedTrue(Long userId);

    @Query("SELECT AVG(p.effortLevel) FROM Progress p WHERE p.user.id = :userId")
    Double avgEffortLevelByUserId(@Param("userId") Long userId);

    @Query("SELECT AVG(p.effortLevel) FROM Progress p WHERE p.user.id = :userId " +
            "AND p.workoutSession.sessionDate BETWEEN :start AND :end")
    Double avgEffortLevelByUserAndPeriod(@Param("userId") Long userId,
                                         @Param("start") LocalDate start,
                                         @Param("end") LocalDate end);

}