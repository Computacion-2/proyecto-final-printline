package com.icesi.activity.repository;

import com.icesi.activity.model.WorkoutSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {

    List<WorkoutSession> findByUserId(Long userId);

    List<WorkoutSession> findByUserIdOrderBySessionDateDesc(Long userId);

    List<WorkoutSession> findByUserIdAndSessionDateBetween(Long userId, LocalDate start, LocalDate end);

    List<WorkoutSession> findByUserIdAndSessionDateBetweenOrderBySessionDateDesc(
            Long userId, LocalDate start, LocalDate end);

    List<WorkoutSession> findByRoutineId(Long routineId);

    List<WorkoutSession> findBySessionDate(LocalDate sessionDate);

    long countByUserId(Long userId);

    Page<WorkoutSession> findByUserIdOrderBySessionDateDesc(Long userId, Pageable pageable);

    List<WorkoutSession> findLatestByUserId(Long userId, PageRequest of);
}