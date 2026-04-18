package com.icesi.activity.service;

import com.icesi.activity.model.Exercise;
import com.icesi.activity.model.Progress;
import com.icesi.activity.model.User;
import com.icesi.activity.model.WorkoutSession;
import com.icesi.activity.repository.ExerciseRepository;
import com.icesi.activity.repository.ProgressRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.WorkoutSessionRepository;
import com.icesi.activity.service.impl.ProgressServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProgressServiceImpl – Tests unitarios")
class ProgressServiceTest {

    @Mock private ProgressRepository       progressRepository;
    @Mock private UserRepository           userRepository;
    @Mock private ExerciseRepository       exerciseRepository;
    @Mock private WorkoutSessionRepository sessionRepository;

    @InjectMocks
    private ProgressServiceImpl progressService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private User          user;
    private Exercise      exercise;
    private WorkoutSession session;
    private Progress      prog1, prog2;

    @BeforeEach
    void setUp() {
        user = new User(); user.setId(1L); user.setName("Est"); user.setActive(true);

        exercise = new Exercise(); exercise.setId(5L);
        exercise.setExerciseName("Sentadilla"); exercise.setIsActive(true);

        session = new WorkoutSession();
        session.setId(10L); session.setUser(user);
        session.setSessionDate(LocalDate.now());
        session.setStartTime(LocalDateTime.now().minusHours(1));

        prog1 = new Progress(); prog1.setId(1L);
        prog1.setUser(user); prog1.setExercise(exercise); prog1.setWorkoutSession(session);
        prog1.setCompletedSets(3); prog1.setCompletedReps(12);
        prog1.setEffortLevel(7); prog1.setIsCompleted(true);

        prog2 = new Progress(); prog2.setId(2L);
        prog2.setUser(user); prog2.setExercise(exercise); prog2.setWorkoutSession(session);
        prog2.setCompletedSets(3); prog2.setCompletedReps(10);
        prog2.setEffortLevel(6); prog2.setIsCompleted(false);
    }

    // record()
    @Nested @DisplayName("record()")
    class RecordTests {

        @Test @DisplayName("✅ Registra progreso correctamente")
        void record_Success() {
            Progress input = new Progress();
            input.setCompletedSets(4); input.setEffortLevel(8);

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(5L)).thenReturn(Optional.of(exercise));
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));
            when(progressRepository.save(any())).thenAnswer(inv -> {
                Progress p = inv.getArgument(0); p.setId(99L); return p;
            });

            Progress result = progressService.record(input, 1L, 5L, 10L);

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getUser()).isEqualTo(user);
            assertThat(result.getExercise()).isEqualTo(exercise);
            assertThat(result.getIsCompleted()).isFalse();
            verify(progressRepository).save(input);
        }

        @Test @DisplayName("✅ isCompleted se inicializa en false si viene null")
        void record_NullIsCompleted_DefaultsFalse() {
            Progress input = new Progress(); input.setEffortLevel(5);

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(5L)).thenReturn(Optional.of(exercise));
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));
            when(progressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Progress result = progressService.record(input, 1L, 5L, 10L);
            assertThat(result.getIsCompleted()).isFalse();
        }

        @Test @DisplayName("❌ effortLevel > 10 lanza excepción")
        void record_EffortLevelTooHigh() {
            Progress input = new Progress(); input.setEffortLevel(11);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(5L)).thenReturn(Optional.of(exercise));
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));

            assertThatThrownBy(() -> progressService.record(input, 1L, 5L, 10L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("1 y 10");
        }

        @Test @DisplayName("❌ effortLevel < 1 lanza excepción")
        void record_EffortLevelTooLow() {
            Progress input = new Progress(); input.setEffortLevel(0);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(5L)).thenReturn(Optional.of(exercise));
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));

            assertThatThrownBy(() -> progressService.record(input, 1L, 5L, 10L))
                    .isInstanceOf(RuntimeException.class);
        }

        @Test @DisplayName("❌ Usuario no encontrado lanza excepción")
        void record_UserNotFound() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> progressService.record(new Progress(), 99L, 5L, 10L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Usuario no encontrado");
        }

        @Test @DisplayName("❌ Ejercicio no encontrado lanza excepción")
        void record_ExerciseNotFound() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> progressService.record(new Progress(), 1L, 99L, 10L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Ejercicio no encontrado");
        }

        @Test @DisplayName("❌ Sesión no encontrada lanza excepción")
        void record_SessionNotFound() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(5L)).thenReturn(Optional.of(exercise));
            when(sessionRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> progressService.record(new Progress(), 1L, 5L, 99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Sesión no encontrada");
        }
    }

    // update()
    @Nested @DisplayName("update()")
    class UpdateTests {

        @Test @DisplayName("✅ Actualiza campos opcionales correctamente")
        void update_Success() {
            Progress details = new Progress();
            details.setCompletedReps(15); details.setEffortLevel(9);
            details.setIsCompleted(true); details.setWeightUsed(BigDecimal.valueOf(60));
            details.setNotesText("Gran esfuerzo");

            when(progressRepository.findById(1L)).thenReturn(Optional.of(prog1));
            when(progressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Progress result = progressService.update(1L, details);

            assertThat(result.getCompletedReps()).isEqualTo(15);
            assertThat(result.getEffortLevel()).isEqualTo(9);
            assertThat(result.getIsCompleted()).isTrue();
            assertThat(result.getNotesText()).isEqualTo("Gran esfuerzo");
        }

        @Test @DisplayName("✅ Campos null no sobreescriben valores existentes")
        void update_NullFields_KeepExisting() {
            Progress details = new Progress(); // todo null

            when(progressRepository.findById(1L)).thenReturn(Optional.of(prog1));
            when(progressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Progress result = progressService.update(1L, details);

            assertThat(result.getCompletedSets()).isEqualTo(3);
            assertThat(result.getEffortLevel()).isEqualTo(7);
        }

        @Test @DisplayName("❌ effortLevel fuera de rango en update lanza excepción")
        void update_InvalidEffort() {
            Progress details = new Progress(); details.setEffortLevel(15);
            when(progressRepository.findById(1L)).thenReturn(Optional.of(prog1));
            assertThatThrownBy(() -> progressService.update(1L, details))
                    .isInstanceOf(RuntimeException.class);
        }

        @Test @DisplayName("❌ Registro no encontrado lanza excepción")
        void update_NotFound() {
            when(progressRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> progressService.update(99L, new Progress()))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Registro de progreso no encontrado");
        }
    }

    // READ queries
    @Nested @DisplayName("Consultas")
    class ReadTests {

        @Test @DisplayName("✅ findById retorna progreso existente")
        void findById_Found() {
            when(progressRepository.findById(1L)).thenReturn(Optional.of(prog1));
            assertThat(progressService.findById(1L)).isPresent();
        }

        @Test @DisplayName("❌ findById retorna vacío si no existe")
        void findById_Empty() {
            when(progressRepository.findById(99L)).thenReturn(Optional.empty());
            assertThat(progressService.findById(99L)).isEmpty();
        }

        @Test @DisplayName("✅ findAll retorna lista completa")
        void findAll() {
            when(progressRepository.findAll()).thenReturn(List.of(prog1, prog2));
            assertThat(progressService.findAll()).hasSize(2);
        }

        @Test @DisplayName("✅ findByUser filtra por usuario")
        void findByUser() {
            when(progressRepository.findByUserIdOrderByIdDesc(1L)).thenReturn(List.of(prog1, prog2));
            assertThat(progressService.findByUser(1L)).hasSize(2);
        }

        @Test @DisplayName("✅ findBySession filtra por sesión")
        void findBySession() {
            when(progressRepository.findByWorkoutSessionId(10L)).thenReturn(List.of(prog1));
            assertThat(progressService.findBySession(10L)).hasSize(1);
        }

        @Test @DisplayName("✅ findByUserAndPeriod filtra por rango de fechas")
        void findByUserAndPeriod() {
            LocalDate from = LocalDate.now().minusDays(7);
            LocalDate to   = LocalDate.now();
            when(progressRepository.findByUserIdAndWorkoutSessionSessionDateBetween(1L, from, to))
                    .thenReturn(List.of(prog1));
            assertThat(progressService.findByUserAndPeriod(1L, from, to)).hasSize(1);
        }

        @Test @DisplayName("✅ findByUserAndExercise filtra por usuario y ejercicio")
        void findByUserAndExercise() {
            when(progressRepository.findByUserIdAndExerciseId(1L, 5L)).thenReturn(List.of(prog1));
            assertThat(progressService.findByUserAndExercise(1L, 5L)).hasSize(1);
        }

        @Test @DisplayName("✅ findCompletedByUser retorna solo completados")
        void findCompletedByUser() {
            when(progressRepository.findByUserIdAndIsCompletedTrue(1L)).thenReturn(List.of(prog1));
            List<Progress> result = progressService.findCompletedByUser(1L);
            assertThat(result).allMatch(Progress::getIsCompleted);
        }
    }

    // Stats
    @Nested @DisplayName("Stats: getStatsByUser() / getWeeklyStats() / avgEffortLevel()")
    class StatsTests {

        @Test @DisplayName("✅ getStatsByUser retorna mapa con claves esperadas")
        void getStatsByUser_HasExpectedKeys() {
            when(sessionRepository.countByUserId(1L)).thenReturn(10L);
            when(progressRepository.countByUserIdAndIsCompletedTrue(1L)).thenReturn(25L);
            when(progressRepository.avgEffortLevelByUserId(1L)).thenReturn(7.5);
            when(progressRepository.findByUserIdAndWorkoutSessionSessionDateBetween(
                    eq(1L), any(LocalDate.class), any(LocalDate.class)))
                    .thenReturn(List.of(prog1, prog2));

            Map<String, Object> stats = progressService.getStatsByUser(1L);

            assertThat(stats).containsKeys(
                    "totalSessions", "completedExercises",
                    "avgEffortLevel", "progressLast30Days");
            assertThat(stats.get("totalSessions")).isEqualTo(10L);
            assertThat(stats.get("completedExercises")).isEqualTo(25L);
            assertThat(stats.get("avgEffortLevel")).isEqualTo(7.5);
            assertThat(stats.get("progressLast30Days")).isEqualTo(2);
        }

        @Test @DisplayName("✅ getWeeklyStats retorna desglose por día de la semana")
        void getWeeklyStats_HasDayBreakdown() {
            when(progressRepository.findByUserIdAndWorkoutSessionSessionDateBetween(
                    eq(1L), any(LocalDate.class), any(LocalDate.class)))
                    .thenReturn(List.of(prog1));
            when(progressRepository.avgEffortLevelByUserAndPeriod(
                    eq(1L), any(LocalDate.class), any(LocalDate.class)))
                    .thenReturn(7.0);

            Map<String, Object> weekly = progressService.getWeeklyStats(1L);

            assertThat(weekly).containsKeys(
                    "weekStart", "weekEnd", "totalRecords",
                    "completedExercises", "avgEffortLevel", "byDayOfWeek");
            @SuppressWarnings("unchecked")
            Map<String, Long> byDay = (Map<String, Long>) weekly.get("byDayOfWeek");
            assertThat(byDay).containsKeys("MONDAY", "TUESDAY", "WEDNESDAY",
                    "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY");
        }

        @Test @DisplayName("✅ avgEffortLevel delega en repositorio")
        void avgEffortLevel_Delegates() {
            when(progressRepository.avgEffortLevelByUserId(1L)).thenReturn(6.8);
            assertThat(progressService.avgEffortLevel(1L)).isEqualTo(6.8);
        }

        @Test @DisplayName("✅ avgEffortLevel retorna null cuando no hay datos")
        void avgEffortLevel_NoData_ReturnsNull() {
            when(progressRepository.avgEffortLevelByUserId(1L)).thenReturn(null);
            assertThat(progressService.avgEffortLevel(1L)).isNull();
        }
    }

    // delete
    @Nested @DisplayName("delete()")
    class DeleteTests {

        @Test @DisplayName("✅ Elimina registro existente")
        void delete_Success() {
            when(progressRepository.existsById(1L)).thenReturn(true);
            doNothing().when(progressRepository).deleteById(1L);
            progressService.delete(1L);
            verify(progressRepository).deleteById(1L);
        }

        @Test @DisplayName("❌ Registro no encontrado lanza excepción")
        void delete_NotFound() {
            when(progressRepository.existsById(99L)).thenReturn(false);
            assertThatThrownBy(() -> progressService.delete(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Registro de progreso no encontrado");
        }
    }
}