package com.icesi.activity.service;

import com.icesi.activity.model.Exercise;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.ExerciseRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.impl.ExerciseServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExerciseServiceImpl – Tests unitarios")
class ExerciseServiceTest {

    @Mock private ExerciseRepository exerciseRepository;
    @Mock private UserRepository     userRepository;

    @InjectMocks
    private ExerciseServiceImpl exerciseService;

    private User     creator;
    private Exercise predefined;
    private Exercise custom;

    @BeforeEach
    void setUp() {
        creator = new User();
        creator.setId(1L);
        creator.setName("Entrenador");
        creator.setEmail("trainer@icesi.edu.co");
        creator.setActive(true);

        predefined = new Exercise();
        predefined.setId(1L);
        predefined.setExerciseName("Sentadilla");
        predefined.setExerciseType("FUERZA");
        predefined.setExerciseDesc("Ejercicio de piernas");
        predefined.setDifficultyLevel("INTERMEDIO");
        predefined.setEstimatedDuration(20);
        predefined.setIsPredefined(true);
        predefined.setIsActive(true);
        predefined.setCreatedBy(creator);

        custom = new Exercise();
        custom.setId(2L);
        custom.setExerciseName("Burpee personalizado");
        custom.setExerciseType("CARDIO");
        custom.setExerciseDesc("Variante de burpee");
        custom.setDifficultyLevel("AVANZADO");
        custom.setEstimatedDuration(15);
        custom.setIsPredefined(false);
        custom.setIsActive(true);
        custom.setCreatedBy(creator);
    }

    // =========================================================================
    // CREATE
    // =========================================================================
    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("✅ Crea ejercicio correctamente con usuario existente")
        void create_Success() {
            Exercise input = new Exercise();
            input.setExerciseName("Press de banca");
            input.setExerciseType("FUERZA");
            input.setExerciseDesc("Empuje horizontal");
            input.setDifficultyLevel("INTERMEDIO");

            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            when(exerciseRepository.save(any(Exercise.class))).thenAnswer(inv -> {
                Exercise e = inv.getArgument(0); e.setId(10L); return e;
            });

            Exercise result = exerciseService.create(input, 1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(10L);
            assertThat(result.getCreatedBy()).isEqualTo(creator);
            assertThat(result.getIsActive()).isTrue();

            verify(userRepository).findById(1L);
            verify(exerciseRepository).save(input);
        }

        @Test
        @DisplayName("✅ isPredefined se fuerza a false si viene null")
        void create_NullIsPredefined_DefaultsFalse() {
            Exercise input = new Exercise();
            input.setExerciseName("Test");
            input.setExerciseType("CARDIO");
            input.setExerciseDesc("desc");
            input.setDifficultyLevel("PRINCIPIANTE");
            input.setIsPredefined(null);

            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            when(exerciseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Exercise result = exerciseService.create(input, 1L);

            assertThat(result.getIsPredefined()).isFalse();
        }

        @Test
        @DisplayName("❌ Lanza excepción si el usuario creador no existe")
        void create_CreatorNotFound_ThrowsException() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> exerciseService.create(new Exercise(), 99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario creador no encontrado");

            verify(exerciseRepository, never()).save(any());
        }
    }

    // =========================================================================
    // UPDATE
    // =========================================================================
    @Nested
    @DisplayName("update()")
    class UpdateTests {

        @Test
        @DisplayName("✅ Actualiza todos los campos del ejercicio")
        void update_Success() {
            Exercise details = new Exercise();
            details.setExerciseName("Sentadilla Búlgara");
            details.setExerciseType("FUERZA");
            details.setExerciseDesc("Variante unilateral");
            details.setDifficultyLevel("AVANZADO");
            details.setEstimatedDuration(25);
            details.setVideoUrl("https://video.com/bulgara");
            details.setImageUrl("https://img.com/bulgara");
            details.setIsPredefined(true);

            when(exerciseRepository.findById(1L)).thenReturn(Optional.of(predefined));
            when(exerciseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Exercise result = exerciseService.update(1L, details);

            assertThat(result.getExerciseName()).isEqualTo("Sentadilla Búlgara");
            assertThat(result.getDifficultyLevel()).isEqualTo("AVANZADO");
            assertThat(result.getVideoUrl()).isEqualTo("https://video.com/bulgara");
            assertThat(result.getIsPredefined()).isTrue();

            verify(exerciseRepository).findById(1L);
            verify(exerciseRepository).save(predefined);
        }

        @Test
        @DisplayName("✅ isPredefined no cambia si viene null en details")
        void update_NullIsPredefined_KeepsExisting() {
            Exercise details = new Exercise();
            details.setExerciseName("Sentadilla v2");
            details.setExerciseType("FUERZA");
            details.setExerciseDesc("desc");
            details.setDifficultyLevel("AVANZADO");
            details.setIsPredefined(null);

            when(exerciseRepository.findById(1L)).thenReturn(Optional.of(predefined));
            when(exerciseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Exercise result = exerciseService.update(1L, details);

            // isPredefined original era true, debe mantenerse
            assertThat(result.getIsPredefined()).isTrue();
        }

        @Test
        @DisplayName("❌ Lanza excepción si el ejercicio no existe")
        void update_NotFound_ThrowsException() {
            when(exerciseRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> exerciseService.update(99L, new Exercise()))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Ejercicio no encontrado");

            verify(exerciseRepository, never()).save(any());
        }
    }

    // =========================================================================
    // READ
    // =========================================================================
    @Nested
    @DisplayName("Consultas (findById / findAll / findActive / findPredefined / findByType / findByCreator)")
    class ReadTests {

        @Test
        @DisplayName("✅ findById retorna ejercicio existente")
        void findById_Found() {
            when(exerciseRepository.findById(1L)).thenReturn(Optional.of(predefined));

            Optional<Exercise> result = exerciseService.findById(1L);

            assertThat(result).isPresent();
            assertThat(result.get().getExerciseName()).isEqualTo("Sentadilla");
        }

        @Test
        @DisplayName("❌ findById retorna vacío si no existe")
        void findById_NotFound() {
            when(exerciseRepository.findById(99L)).thenReturn(Optional.empty());

            Optional<Exercise> result = exerciseService.findById(99L);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("✅ findAll retorna todos los ejercicios")
        void findAll_ReturnsList() {
            when(exerciseRepository.findAll()).thenReturn(List.of(predefined, custom));

            List<Exercise> result = exerciseService.findAll();

            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("✅ findActive retorna solo ejercicios activos")
        void findActive_ReturnsOnlyActive() {
            Exercise inactive = new Exercise();
            inactive.setIsActive(false);

            when(exerciseRepository.findAll()).thenReturn(List.of(predefined, custom, inactive));

            List<Exercise> result = exerciseService.findActive();

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(Exercise::getIsActive);
        }

        @Test
        @DisplayName("✅ findPredefined retorna solo predefinidos")
        void findPredefined_OnlyPredefined() {
            when(exerciseRepository.findByIsPredefinedTrue()).thenReturn(List.of(predefined));

            List<Exercise> result = exerciseService.findPredefined();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsPredefined()).isTrue();
        }

        @Test
        @DisplayName("✅ findByType filtra por tipo correctamente")
        void findByType_FiltersByType() {
            when(exerciseRepository.findByExerciseType("FUERZA")).thenReturn(List.of(predefined));

            List<Exercise> result = exerciseService.findByType("FUERZA");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getExerciseType()).isEqualTo("FUERZA");
        }

        @Test
        @DisplayName("✅ findByCreator filtra por creador")
        void findByCreator_FiltersByCreator() {
            when(exerciseRepository.findByCreatedById(1L)).thenReturn(List.of(predefined, custom));

            List<Exercise> result = exerciseService.findByCreator(1L);

            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("✅ findActive con lista vacía retorna lista vacía")
        void findActive_EmptyRepository_ReturnsEmpty() {
            when(exerciseRepository.findAll()).thenReturn(List.of());

            List<Exercise> result = exerciseService.findActive();

            assertThat(result).isEmpty();
        }
    }

    // =========================================================================
    // DELETE (soft)
    // =========================================================================
    @Nested
    @DisplayName("delete()")
    class DeleteTests {

        @Test
        @DisplayName("✅ Soft-delete: isActive se pone en false")
        void delete_SetsIsActiveFalse() {
            when(exerciseRepository.findById(1L)).thenReturn(Optional.of(predefined));
            when(exerciseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            exerciseService.delete(1L);

            assertThat(predefined.getIsActive()).isFalse();
            verify(exerciseRepository).save(predefined);
        }

        @Test
        @DisplayName("❌ Lanza excepción si el ejercicio a eliminar no existe")
        void delete_NotFound_ThrowsException() {
            when(exerciseRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> exerciseService.delete(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Ejercicio no encontrado");

            verify(exerciseRepository, never()).save(any());
        }
    }
}