package com.icesi.activity.service;

import com.icesi.activity.model.Routine;
import com.icesi.activity.model.User;
import com.icesi.activity.model.WorkoutSession;
import com.icesi.activity.repository.RoutineRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.WorkoutSessionRepository;
import com.icesi.activity.service.impl.WorkoutSessionServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WorkoutSessionServiceImpl – Tests unitarios")
class WorkoutSessionServiceTest {

    @Mock private WorkoutSessionRepository sessionRepository;
    @Mock private UserRepository           userRepository;
    @Mock private RoutineRepository        routineRepository;

    @InjectMocks
    private WorkoutSessionServiceImpl sessionService;

    private User         user;
    private Routine      routine;
    private WorkoutSession openSession;
    private WorkoutSession closedSession;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Estudiante");
        user.setActive(true);

        routine = new Routine();
        routine.setId(10L);
        routine.setRoutineName("Full Body");
        routine.setIsActive(true);

        openSession = new WorkoutSession();
        openSession.setId(1L);
        openSession.setUser(user);
        openSession.setSessionDate(LocalDate.now());
        openSession.setStartTime(LocalDateTime.now().minusHours(1));
        openSession.setProgresses(new ArrayList<>());

        closedSession = new WorkoutSession();
        closedSession.setId(2L);
        closedSession.setUser(user);
        closedSession.setSessionDate(LocalDate.now().minusDays(1));
        closedSession.setStartTime(LocalDateTime.now().minusDays(1).minusHours(2));
        closedSession.setEndTime(LocalDateTime.now().minusDays(1).minusHours(1));
        closedSession.setProgresses(new ArrayList<>());
    }

    // startSession
    @Nested @DisplayName("startSession()")
    class StartSessionTests {

        @Test @DisplayName("✅ Inicia sesión sin rutina")
        void startSession_NoRoutine_Success() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(sessionRepository.save(any())).thenAnswer(inv -> {
                WorkoutSession s = inv.getArgument(0); s.setId(99L); return s;
            });

            WorkoutSession result = sessionService.startSession(1L, null);

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getSessionDate()).isEqualTo(LocalDate.now());
            assertThat(result.getStartTime()).isNotNull();
            assertThat(result.getRoutine()).isNull();
            verify(sessionRepository).save(any(WorkoutSession.class));
        }

        @Test @DisplayName("✅ Inicia sesión con rutina asignada")
        void startSession_WithRoutine_Success() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(routineRepository.findById(10L)).thenReturn(Optional.of(routine));
            when(sessionRepository.save(any())).thenAnswer(inv -> {
                WorkoutSession s = inv.getArgument(0); s.setId(5L); return s;
            });

            WorkoutSession result = sessionService.startSession(1L, 10L);

            assertThat(result.getRoutine()).isEqualTo(routine);
        }

        @Test @DisplayName("❌ Usuario no encontrado lanza excepción")
        void startSession_UserNotFound() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> sessionService.startSession(99L, null))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario no encontrado");
            verify(sessionRepository, never()).save(any());
        }

        @Test @DisplayName("❌ Rutina no encontrada lanza excepción")
        void startSession_RoutineNotFound() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(routineRepository.findById(999L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> sessionService.startSession(1L, 999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Rutina no encontrada");
        }
    }

    // endSession
    @Nested @DisplayName("endSession()")
    class EndSessionTests {

        @Test @DisplayName("✅ Finaliza sesión abierta correctamente")
        void endSession_Success() {
            when(sessionRepository.findById(1L)).thenReturn(Optional.of(openSession));
            when(sessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            WorkoutSession result = sessionService.endSession(1L);

            assertThat(result.getEndTime()).isNotNull();
            verify(sessionRepository).save(openSession);
        }

        @Test @DisplayName("❌ Sesión ya finalizada lanza excepción")
        void endSession_AlreadyClosed() {
            when(sessionRepository.findById(2L)).thenReturn(Optional.of(closedSession));
            assertThatThrownBy(() -> sessionService.endSession(2L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("La sesión ya fue finalizada");
            verify(sessionRepository, never()).save(any());
        }

        @Test @DisplayName("❌ Sesión no encontrada lanza excepción")
        void endSession_NotFound() {
            when(sessionRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> sessionService.endSession(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Sesión no encontrada");
        }
    }

    // update
    @Nested @DisplayName("update()")
    class UpdateTests {

        @Test @DisplayName("✅ Actualiza notas correctamente")
        void update_Notes_Success() {
            WorkoutSession details = new WorkoutSession();
            details.setNotesText("Excelente sesión de hoy");

            when(sessionRepository.findById(1L)).thenReturn(Optional.of(openSession));
            when(sessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            WorkoutSession result = sessionService.update(1L, details);

            assertThat(result.getNotesText()).isEqualTo("Excelente sesión de hoy");
        }

        @Test @DisplayName("❌ Sesión no encontrada lanza excepción")
        void update_NotFound() {
            when(sessionRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> sessionService.update(99L, new WorkoutSession()))
                    .isInstanceOf(RuntimeException.class).hasMessage("Sesión no encontrada");
        }
    }

    // CRUD READ
    @Nested @DisplayName("Consultas")
    class ReadTests {

        @Test @DisplayName("✅ findById retorna sesión existente")
        void findById_Found() {
            when(sessionRepository.findById(1L)).thenReturn(Optional.of(openSession));
            assertThat(sessionService.findById(1L)).isPresent();
        }

        @Test @DisplayName("❌ findById retorna vacío")
        void findById_Empty() {
            when(sessionRepository.findById(99L)).thenReturn(Optional.empty());
            assertThat(sessionService.findById(99L)).isEmpty();
        }

        @Test @DisplayName("✅ findAll devuelve lista completa")
        void findAll() {
            when(sessionRepository.findAll()).thenReturn(List.of(openSession, closedSession));
            assertThat(sessionService.findAll()).hasSize(2);
        }

        @Test @DisplayName("✅ findByUser filtra por usuario")
        void findByUser() {
            when(sessionRepository.findByUserIdOrderBySessionDateDesc(1L))
                    .thenReturn(List.of(openSession, closedSession));
            assertThat(sessionService.findByUser(1L)).hasSize(2);
        }

        @Test @DisplayName("✅ findByUserAndPeriod filtra por rango de fechas")
        void findByUserAndPeriod() {
            LocalDate from = LocalDate.now().minusDays(7);
            LocalDate to   = LocalDate.now();
            when(sessionRepository.findByUserIdAndSessionDateBetweenOrderBySessionDateDesc(1L, from, to))
                    .thenReturn(List.of(openSession));
            assertThat(sessionService.findByUserAndPeriod(1L, from, to)).hasSize(1);
        }

        @Test @DisplayName("✅ findRecent delega con Pageable")
        void findRecent() {
            when(sessionRepository.findLatestByUserId(eq(1L), (org.springframework.data.domain.PageRequest) any(Pageable.class)))
                    .thenReturn(List.of(openSession));
            assertThat(sessionService.findRecent(1L, 3)).hasSize(1);
        }

        @Test @DisplayName("✅ countByUser retorna conteo correcto")
        void countByUser() {
            when(sessionRepository.countByUserId(1L)).thenReturn(5L);
            assertThat(sessionService.countByUser(1L)).isEqualTo(5L);
        }
    }

    // =========================================================================
    // delete
    // =========================================================================
    @Nested @DisplayName("delete()")
    class DeleteTests {

        @Test @DisplayName("✅ Elimina sesión existente")
        void delete_Success() {
            when(sessionRepository.existsById(1L)).thenReturn(true);
            doNothing().when(sessionRepository).deleteById(1L);
            sessionService.delete(1L);
            verify(sessionRepository).deleteById(1L);
        }

        @Test @DisplayName("❌ Sesión no encontrada lanza excepción")
        void delete_NotFound() {
            when(sessionRepository.existsById(99L)).thenReturn(false);
            assertThatThrownBy(() -> sessionService.delete(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Sesión no encontrada");
            verify(sessionRepository, never()).deleteById(any());
        }
    }
}