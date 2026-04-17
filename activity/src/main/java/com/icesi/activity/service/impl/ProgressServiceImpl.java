package com.icesi.activity.service.impl;

import com.icesi.activity.model.Exercise;
import com.icesi.activity.model.Progress;
import com.icesi.activity.model.User;
import com.icesi.activity.model.WorkoutSession;
import com.icesi.activity.repository.ExerciseRepository;
import com.icesi.activity.repository.ProgressRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.WorkoutSessionRepository;
import com.icesi.activity.service.IProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements IProgressService {

    private final ProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutSessionRepository sessionRepository;

    @Override
    @Transactional
    public Progress record(Progress progress, Long userId, Long exerciseId, Long sessionId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Ejercicio no encontrado"));
        WorkoutSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Sesión no encontrada"));

        // Validate effort level range
        if (progress.getEffortLevel() != null &&
                (progress.getEffortLevel() < 1 || progress.getEffortLevel() > 10)) {
            throw new RuntimeException("El nivel de esfuerzo debe estar entre 1 y 10");
        }

        progress.setUser(user);
        progress.setExercise(exercise);
        progress.setWorkoutSession(session);
        if (progress.getIsCompleted() == null) progress.setIsCompleted(false);

        return progressRepository.save(progress);
    }

    @Override
    @Transactional
    public Progress update(Long id, Progress details) {
        Progress p = progressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro de progreso no encontrado"));

        if (details.getCompletedSets()  != null) p.setCompletedSets(details.getCompletedSets());
        if (details.getCompletedReps()  != null) p.setCompletedReps(details.getCompletedReps());
        if (details.getCompletedTime()  != null) p.setCompletedTime(details.getCompletedTime());
        if (details.getWeightUsed()     != null) p.setWeightUsed(details.getWeightUsed());
        if (details.getEffortLevel()    != null) {
            if (details.getEffortLevel() < 1 || details.getEffortLevel() > 10) {
                throw new RuntimeException("El nivel de esfuerzo debe estar entre 1 y 10");
            }
            p.setEffortLevel(details.getEffortLevel());
        }
        if (details.getNotesText()      != null) p.setNotesText(details.getNotesText());
        if (details.getIsCompleted()    != null) p.setIsCompleted(details.getIsCompleted());
        if (details.getHeartRate()      != null) p.setHeartRate(details.getHeartRate());
        if (details.getDistanceValue()  != null) p.setDistanceValue(details.getDistanceValue());

        return progressRepository.save(p);
    }

    @Override
    public Optional<Progress> findById(Long id) {
        return progressRepository.findById(id);
    }

    @Override
    public List<Progress> findAll() {
        return progressRepository.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!progressRepository.existsById(id)) {
            throw new RuntimeException("Registro de progreso no encontrado");
        }
        progressRepository.deleteById(id);
    }

    @Override
    public List<Progress> findByUser(Long userId) {
        return progressRepository.findByUserIdOrderByIdDesc(userId);
    }

    @Override
    public List<Progress> findBySession(Long sessionId) {
        return progressRepository.findByWorkoutSessionId(sessionId);
    }

    @Override
    public List<Progress> findByUserAndPeriod(Long userId, LocalDate from, LocalDate to) {
        return progressRepository.findByUserIdAndWorkoutSessionSessionDateBetween(userId, from, to);
    }

    @Override
    public List<Progress> findByUserAndExercise(Long userId, Long exerciseId) {
        return progressRepository.findByUserIdAndExerciseId(userId, exerciseId);
    }

    @Override
    public List<Progress> findCompletedByUser(Long userId) {
        return progressRepository.findByUserIdAndIsCompletedTrue(userId);
    }

    @Override
    public Map<String, Object> getStatsByUser(Long userId) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalSessions",      sessionRepository.countByUserId(userId));
        stats.put("completedExercises", progressRepository.countByUserIdAndIsCompletedTrue(userId));
        stats.put("avgEffortLevel",     progressRepository.avgEffortLevelByUserId(userId));

        // Last 30 days
        LocalDate today = LocalDate.now();
        List<Progress> last30 = progressRepository
                .findByUserIdAndWorkoutSessionSessionDateBetween(userId, today.minusDays(30), today);
        stats.put("progressLast30Days", last30.size());

        return stats;
    }

    @Override
    public Map<String, Object> getWeeklyStats(Long userId) {
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd   = weekStart.plusDays(6);

        List<Progress> weekProgress = progressRepository
                .findByUserIdAndWorkoutSessionSessionDateBetween(userId, weekStart, weekEnd);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("weekStart",          weekStart.toString());
        stats.put("weekEnd",            weekEnd.toString());
        stats.put("totalRecords",        weekProgress.size());
        stats.put("completedExercises",  weekProgress.stream().filter(Progress::getIsCompleted).count());
        stats.put("avgEffortLevel",
                progressRepository.avgEffortLevelByUserAndPeriod(userId, weekStart, weekEnd));

        // Day-by-day breakdown
        Map<String, Long> byDay = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            String dayName = day.name();
            long count = weekProgress.stream()
                    .filter(p -> p.getWorkoutSession().getSessionDate()
                            .getDayOfWeek() == day)
                    .count();
            byDay.put(dayName, count);
        }
        stats.put("byDayOfWeek", byDay);
        return stats;
    }

    @Override
    public Double avgEffortLevel(Long userId) {
        return progressRepository.avgEffortLevelByUserId(userId);
    }
}
