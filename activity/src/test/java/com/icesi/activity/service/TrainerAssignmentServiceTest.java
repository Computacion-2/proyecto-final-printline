
package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.TrainerAssignmentRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.impl.TrainerAssignmentServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TrainerAssignmentServiceImpl – Tests unitarios")
class TrainerAssignmentServiceTest {

    @Mock private TrainerAssignmentRepository assignmentRepository;
    @Mock private UserRepository              userRepository;

    @InjectMocks
    private TrainerAssignmentServiceImpl assignmentService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private User   trainer;
    private User   student;
    private User   plainUser;
    private TrainerAssignment activeAssignment;

    @BeforeEach
    void setUp() {
        Role trainerRole = new Role();
        trainerRole.setId(2L); trainerRole.setName("TRAINER"); trainerRole.setActive(true);

        UserRole trainerUserRole = new UserRole();
        trainerUserRole.setId(new UserRole.UserRoleId(10L, 2L));
        trainerUserRole.setRole(trainerRole); trainerUserRole.setIsActive(true);

        trainer = new User(); trainer.setId(10L); trainer.setName("Entrenador");
        trainer.setActive(true); trainer.setUserRoles(List.of(trainerUserRole));

        student = new User(); student.setId(2L); student.setName("Estudiante");
        student.setActive(true); student.setUserRoles(new ArrayList<>());

        plainUser = new User(); plainUser.setId(3L); plainUser.setName("SinRolEntrenador");
        plainUser.setActive(true); plainUser.setUserRoles(new ArrayList<>());

        activeAssignment = new TrainerAssignment();
        activeAssignment.setId(1L); activeAssignment.setTrainer(trainer);
        activeAssignment.setUser(student);
        activeAssignment.setAssignmentDate(LocalDateTime.now()); activeAssignment.setIsActive(true);
    }

    // assign()
    @Nested @DisplayName("assign()")
    class AssignTests {

        @Test @DisplayName("✅ Asigna entrenador a usuario correctamente")
        void assign_Success() {
            when(userRepository.findById(10L)).thenReturn(Optional.of(trainer));
            when(userRepository.findById(2L)).thenReturn(Optional.of(student));
            when(assignmentRepository.findByUserIdAndIsActiveTrue(2L)).thenReturn(Optional.empty());
            when(assignmentRepository.save(any())).thenAnswer(inv -> {
                TrainerAssignment ta = inv.getArgument(0); ta.setId(99L); return ta;
            });

            TrainerAssignment result = assignmentService.assign(10L, 2L, "Notas de prueba");

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getTrainer()).isEqualTo(trainer);
            assertThat(result.getUser()).isEqualTo(student);
            assertThat(result.getIsActive()).isTrue();
            assertThat(result.getNotesText()).isEqualTo("Notas de prueba");
        }

        @Test @DisplayName("❌ El usuario asignado no tiene rol TRAINER lanza excepción")
        void assign_NotATrainer_Throws() {
            when(userRepository.findById(3L)).thenReturn(Optional.of(plainUser));
            when(userRepository.findById(2L)).thenReturn(Optional.of(student));

            assertThatThrownBy(() -> assignmentService.assign(3L, 2L, null))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("rol de entrenador");
        }

        @Test @DisplayName("❌ Usuario ya tiene entrenador activo lanza excepción")
        void assign_AlreadyHasTrainer_Throws() {
            when(userRepository.findById(10L)).thenReturn(Optional.of(trainer));
            when(userRepository.findById(2L)).thenReturn(Optional.of(student));
            when(assignmentRepository.findByUserIdAndIsActiveTrue(2L))
                    .thenReturn(Optional.of(activeAssignment));

            assertThatThrownBy(() -> assignmentService.assign(10L, 2L, null))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("ya tiene un entrenador activo");
        }

        @Test @DisplayName("❌ Entrenador no encontrado lanza excepción")
        void assign_TrainerNotFound_Throws() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> assignmentService.assign(99L, 2L, null))
                    .isInstanceOf(RuntimeException.class).hasMessage("Entrenador no encontrado");
        }

        @Test @DisplayName("❌ Usuario no encontrado lanza excepción")
        void assign_UserNotFound_Throws() {
            when(userRepository.findById(10L)).thenReturn(Optional.of(trainer));
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> assignmentService.assign(10L, 99L, null))
                    .isInstanceOf(RuntimeException.class).hasMessage("Usuario no encontrado");
        }
    }

    // unassign()
    @Nested @DisplayName("unassign()")
    class UnassignTests {

        @Test @DisplayName("✅ Desasigna poniendo isActive=false y endDate")
        void unassign_Success() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(activeAssignment));
            when(assignmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            assignmentService.unassign(1L);

            assertThat(activeAssignment.getIsActive()).isFalse();
            assertThat(activeAssignment.getEndDate()).isNotNull();
        }

        @Test @DisplayName("❌ Asignación no encontrada lanza excepción")
        void unassign_NotFound_Throws() {
            when(assignmentRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> assignmentService.unassign(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Asignación no encontrada");
        }
    }

    // READ / helper queries
    @Nested @DisplayName("Consultas")
    class ReadTests {

        @Test @DisplayName("✅ findById retorna asignación existente")
        void findById_Found() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(activeAssignment));
            assertThat(assignmentService.findById(1L)).isPresent();
        }

        @Test @DisplayName("✅ findAll retorna todas")
        void findAll() {
            when(assignmentRepository.findAll()).thenReturn(List.of(activeAssignment));
            assertThat(assignmentService.findAll()).hasSize(1);
        }

        @Test @DisplayName("✅ findByTrainer delega en repositorio")
        void findByTrainer() {
            when(assignmentRepository.findByTrainerId(10L)).thenReturn(List.of(activeAssignment));
            assertThat(assignmentService.findByTrainer(10L)).hasSize(1);
        }

        @Test @DisplayName("✅ findActiveByTrainer filtra activas")
        void findActiveByTrainer() {
            when(assignmentRepository.findByTrainerIdAndIsActiveTrue(10L))
                    .thenReturn(List.of(activeAssignment));
            assertThat(assignmentService.findActiveByTrainer(10L)).hasSize(1);
        }

        @Test @DisplayName("✅ findActiveByUser retorna asignación activa")
        void findActiveByUser() {
            when(assignmentRepository.findByUserIdAndIsActiveTrue(2L))
                    .thenReturn(Optional.of(activeAssignment));
            assertThat(assignmentService.findActiveByUser(2L)).isPresent();
        }

        @Test @DisplayName("✅ isAssigned delega en repositorio")
        void isAssigned_ReturnsTrue() {
            when(assignmentRepository.existsByTrainerIdAndUserIdAndIsActiveTrue(10L, 2L))
                    .thenReturn(true);
            assertThat(assignmentService.isAssigned(10L, 2L)).isTrue();
        }

        @Test @DisplayName("❌ isAssigned retorna false cuando no existe")
        void isAssigned_ReturnsFalse() {
            when(assignmentRepository.existsByTrainerIdAndUserIdAndIsActiveTrue(10L, 99L))
                    .thenReturn(false);
            assertThat(assignmentService.isAssigned(10L, 99L)).isFalse();
        }
    }

    // update()
    @Test @DisplayName("✅ update() modifica las notas")
    void update_Notes_Success() {
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(activeAssignment));
        when(assignmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TrainerAssignment result = assignmentService.update(1L, "Nuevas notas");
        assertThat(result.getNotesText()).isEqualTo("Nuevas notas");
    }
}