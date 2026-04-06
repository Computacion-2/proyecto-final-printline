package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.impl.RoutineServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoutineServiceImpl – Tests unitarios")
class RoutineServiceTest {

    @Mock private RoutineRepository       routineRepository;
    @Mock private RoutineDetailRepository detailRepository;
    @Mock private UserRepository          userRepository;
    @Mock private ExerciseRepository      exerciseRepository;

    @InjectMocks
    private RoutineServiceImpl routineService;

    private User    owner;
    private Routine personalRoutine;
    private Routine templateRoutine;
    private Exercise exercise;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setName("Estudiante");
        owner.setEmail("student@icesi.edu.co");
        owner.setActive(true);

        exercise = new Exercise();
        exercise.setId(5L);
        exercise.setExerciseName("Plancha");
        exercise.setExerciseType("FUNCIONAL");
        exercise.setIsActive(true);

        personalRoutine = new Routine();
        personalRoutine.setId(1L);
        personalRoutine.setRoutineName("Full Body 3x");
        personalRoutine.setRoutineDesc("Rutina de cuerpo completo");
        personalRoutine.setIsTemplate(false);
        personalRoutine.setIsActive(true);
        personalRoutine.setOwner(owner);
        personalRoutine.setCreatedBy(owner);
        personalRoutine.setCreationDate(LocalDateTime.now());
        personalRoutine.setStartDate(LocalDate.now());
        personalRoutine.setWeeklyFrequency(3);
        personalRoutine.setDetails(new ArrayList<>());

        templateRoutine = new Routine();
        templateRoutine.setId(2L);
        templateRoutine.setRoutineName("Plantilla HIIT");
        templateRoutine.setRoutineDesc("Plantilla oficial");
        templateRoutine.setIsTemplate(true);
        templateRoutine.setIsActive(true);
        templateRoutine.setOwner(owner);
        templateRoutine.setCreatedBy(owner);
        templateRoutine.setCreationDate(LocalDateTime.now());
        templateRoutine.setStartDate(LocalDate.now());
        templateRoutine.setWeeklyFrequency(4);
        templateRoutine.setDetails(new ArrayList<>());
    }

    // =========================================================================
    // CREATE
    // =========================================================================
    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("✅ Crea rutina personal correctamente")
        void create_Success() {
            Routine input = new Routine();
            input.setRoutineName("Mi Rutina");
            input.setIsTemplate(false);

            when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
            when(routineRepository.save(any(Routine.class))).thenAnswer(inv -> {
                Routine r = inv.getArgument(0); r.setId(99L); return r;
            });

            Routine result = routineService.create(input, 1L);

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getOwner()).isEqualTo(owner);
            assertThat(result.getCreatedBy()).isEqualTo(owner);
            assertThat(result.getIsActive()).isTrue();
            assertThat(result.getCreationDate()).isNotNull();
            assertThat(result.getStartDate()).isNotNull();

            verify(userRepository).findById(1L);
            verify(routineRepository).save(input);
        }

        @Test
        @DisplayName("✅ startDate se pone hoy si viene null")
        void create_NullStartDate_SetsToday() {
            Routine input = new Routine();
            input.setRoutineName("Rutina sin fecha");
            input.setStartDate(null);

            when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
            when(routineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Routine result = routineService.create(input, 1L);

            assertThat(result.getStartDate()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("✅ isTemplate se pone false si viene null")
        void create_NullIsTemplate_DefaultsFalse() {
            Routine input = new Routine();
            input.setRoutineName("Rutina null template");
            input.setIsTemplate(null);

            when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
            when(routineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Routine result = routineService.create(input, 1L);

            assertThat(result.getIsTemplate()).isFalse();
        }

        @Test
        @DisplayName("❌ Lanza excepción si el owner no existe")
        void create_OwnerNotFound_ThrowsException() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> routineService.create(new Routine(), 99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario no encontrado");

            verify(routineRepository, never()).save(any());
        }
    }

    // =========================================================================
    // UPDATE
    // =========================================================================
    @Nested
    @DisplayName("update()")
    class UpdateTests {

        @Test
        @DisplayName("✅ Actualiza campos de la rutina correctamente")
        void update_Success() {
            Routine details = new Routine();
            details.setRoutineName("Full Body 5x");
            details.setRoutineDesc("Versión actualizada");
            details.setWeeklyFrequency(5);
            details.setStartDate(LocalDate.now().plusDays(1));
            details.setEndDate(LocalDate.now().plusMonths(3));
            details.setIsTemplate(true);

            when(routineRepository.findById(1L)).thenReturn(Optional.of(personalRoutine));
            when(routineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Routine result = routineService.update(1L, details);

            assertThat(result.getRoutineName()).isEqualTo("Full Body 5x");
            assertThat(result.getWeeklyFrequency()).isEqualTo(5);
            assertThat(result.getIsTemplate()).isTrue();

            verify(routineRepository).findById(1L);
            verify(routineRepository).save(personalRoutine);
        }

        @Test
        @DisplayName("❌ Lanza excepción si la rutina no existe")
        void update_NotFound_ThrowsException() {
            when(routineRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> routineService.update(99L, new Routine()))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Rutina no encontrada");

            verify(routineRepository, never()).save(any());
        }
    }

    // =========================================================================
    // READ
    // =========================================================================
    @Nested
    @DisplayName("Consultas (findById / findAll / findByOwner / findTemplates / findActiveByOwner)")
    class ReadTests {

        @Test
        @DisplayName("✅ findById retorna rutina existente")
        void findById_Found() {
            when(routineRepository.findById(1L)).thenReturn(Optional.of(personalRoutine));

            Optional<Routine> result = routineService.findById(1L);

            assertThat(result).isPresent();
            assertThat(result.get().getRoutineName()).isEqualTo("Full Body 3x");
        }

        @Test
        @DisplayName("❌ findById retorna vacío si no existe")
        void findById_NotFound() {
            when(routineRepository.findById(99L)).thenReturn(Optional.empty());

            assertThat(routineService.findById(99L)).isEmpty();
        }

        @Test
        @DisplayName("✅ findAll retorna todas las rutinas")
        void findAll_ReturnsList() {
            when(routineRepository.findAll()).thenReturn(List.of(personalRoutine, templateRoutine));

            List<Routine> result = routineService.findAll();

            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("✅ findByOwner retorna rutinas del usuario indicado")
        void findByOwner_FiltersCorrectly() {
            when(routineRepository.findByOwnerId(1L)).thenReturn(List.of(personalRoutine));

            List<Routine> result = routineService.findByOwner(1L);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getOwner().getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("✅ findTemplates retorna solo las plantillas")
        void findTemplates_OnlyTemplates() {
            when(routineRepository.findByIsTemplateTrue()).thenReturn(List.of(templateRoutine));

            List<Routine> result = routineService.findTemplates();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsTemplate()).isTrue();
        }

        @Test
        @DisplayName("✅ findActiveByOwner excluye rutinas inactivas")
        void findActiveByOwner_OnlyActive() {
            Routine inactive = new Routine();
            inactive.setIsTemplate(false);
            inactive.setIsActive(false);
            inactive.setOwner(owner);

            when(routineRepository.findByIsTemplateFalseAndOwnerId(1L))
                    .thenReturn(List.of(personalRoutine, inactive));

            List<Routine> result = routineService.findActiveByOwner(1L);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsActive()).isTrue();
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
            when(routineRepository.findById(1L)).thenReturn(Optional.of(personalRoutine));
            when(routineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            routineService.delete(1L);

            assertThat(personalRoutine.getIsActive()).isFalse();
            verify(routineRepository).save(personalRoutine);
        }

        @Test
        @DisplayName("❌ Lanza excepción si la rutina no existe")
        void delete_NotFound_ThrowsException() {
            when(routineRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> routineService.delete(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Rutina no encontrada");

            verify(routineRepository, never()).save(any());
        }
    }

    // =========================================================================
    // ADD / REMOVE EXERCISE
    // =========================================================================
    @Nested
    @DisplayName("addExercise() / removeExercise()")
    class DetailTests {

        @Test
        @DisplayName("✅ addExercise agrega ejercicio a la rutina")
        void addExercise_Success() {
            RoutineDetail detail = new RoutineDetail();
            detail.setExercise(exercise);
            detail.setSetsNumber(3);
            detail.setRepetitions(12);
            detail.setWeekDay("LUNES");

            when(routineRepository.findById(1L)).thenReturn(Optional.of(personalRoutine));
            when(exerciseRepository.findById(5L)).thenReturn(Optional.of(exercise));
            when(detailRepository.findByRoutineId(1L)).thenReturn(List.of());
            when(detailRepository.save(any(RoutineDetail.class))).thenAnswer(inv -> inv.getArgument(0));

            Routine result = routineService.addExercise(1L, detail);

            assertThat(result).isNotNull();
            assertThat(detail.getOrderNumber()).isEqualTo(1); // primer elemento → orden 1
            assertThat(detail.getRoutine()).isEqualTo(personalRoutine);
            assertThat(detail.getExercise()).isEqualTo(exercise);
            verify(detailRepository).save(detail);
        }

        @Test
        @DisplayName("✅ addExercise asigna weekDay default LUNES si viene vacío")
        void addExercise_BlankWeekDay_DefaultsToLunes() {
            RoutineDetail detail = new RoutineDetail();
            detail.setExercise(exercise);
            detail.setWeekDay("");

            when(routineRepository.findById(1L)).thenReturn(Optional.of(personalRoutine));
            when(exerciseRepository.findById(5L)).thenReturn(Optional.of(exercise));
            when(detailRepository.findByRoutineId(1L)).thenReturn(List.of());
            when(detailRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            routineService.addExercise(1L, detail);

            assertThat(detail.getWeekDay()).isEqualTo("LUNES");
        }

        @Test
        @DisplayName("❌ addExercise lanza excepción si la rutina no existe")
        void addExercise_RoutineNotFound_ThrowsException() {
            when(routineRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> routineService.addExercise(99L, new RoutineDetail()))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Rutina no encontrada");
        }

        @Test
        @DisplayName("❌ addExercise lanza excepción si el ejercicio no existe")
        void addExercise_ExerciseNotFound_ThrowsException() {
            RoutineDetail detail = new RoutineDetail();
            Exercise missing = new Exercise(); missing.setId(999L);
            detail.setExercise(missing);

            when(routineRepository.findById(1L)).thenReturn(Optional.of(personalRoutine));
            when(exerciseRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> routineService.addExercise(1L, detail))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Ejercicio no encontrado");
        }

        @Test
        @DisplayName("✅ removeExercise elimina el detalle por ID")
        void removeExercise_CallsDeleteById() {
            doNothing().when(detailRepository).deleteById(10L);

            routineService.removeExercise(10L);

            verify(detailRepository).deleteById(10L);
        }

        @Test
        @DisplayName("✅ getDetails retorna los detalles de la rutina")
        void getDetails_ReturnsList() {
            RoutineDetail d1 = new RoutineDetail(); d1.setId(1L);
            RoutineDetail d2 = new RoutineDetail(); d2.setId(2L);
            when(detailRepository.findByRoutineId(1L)).thenReturn(List.of(d1, d2));

            List<RoutineDetail> result = routineService.getDetails(1L);

            assertThat(result).hasSize(2);
        }
    }

    // =========================================================================
    // ADOPT TEMPLATE
    // =========================================================================
    @Nested
    @DisplayName("adoptTemplate()")
    class AdoptTemplateTests {

        @Test
        @DisplayName("✅ Adoptar plantilla crea una copia con isTemplate=false")
        void adoptTemplate_Success() {
            RoutineDetail templateDetail = new RoutineDetail();
            templateDetail.setId(1L);
            templateDetail.setExercise(exercise);
            templateDetail.setOrderNumber(1);
            templateDetail.setSetsNumber(3);
            templateDetail.setRepetitions(10);
            templateDetail.setWeekDay("MARTES");

            when(routineRepository.findById(2L)).thenReturn(Optional.of(templateRoutine));
            when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
            when(routineRepository.save(any(Routine.class))).thenAnswer(inv -> {
                Routine r = inv.getArgument(0); r.setId(77L); return r;
            });
            when(detailRepository.findByRoutineId(2L)).thenReturn(List.of(templateDetail));
            when(detailRepository.save(any(RoutineDetail.class))).thenAnswer(inv -> inv.getArgument(0));

            Routine copy = routineService.adoptTemplate(2L, 1L);

            assertThat(copy.getId()).isEqualTo(77L);
            assertThat(copy.getIsTemplate()).isFalse();
            assertThat(copy.getOwner()).isEqualTo(owner);
            assertThat(copy.getRoutineName()).contains("copia");

            verify(routineRepository).save(any(Routine.class));
            verify(detailRepository).save(any(RoutineDetail.class));
        }

        @Test
        @DisplayName("❌ Lanza excepción si la rutina base no existe")
        void adoptTemplate_TemplateNotFound_ThrowsException() {
            when(routineRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> routineService.adoptTemplate(99L, 1L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Plantilla no encontrada");
        }

        @Test
        @DisplayName("❌ Lanza excepción si la rutina base no es plantilla")
        void adoptTemplate_NotATemplate_ThrowsException() {
            when(routineRepository.findById(1L)).thenReturn(Optional.of(personalRoutine)); // isTemplate=false

            assertThatThrownBy(() -> routineService.adoptTemplate(1L, 1L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("La rutina seleccionada no es una plantilla");
        }

        @Test
        @DisplayName("❌ Lanza excepción si el usuario adoptante no existe")
        void adoptTemplate_UserNotFound_ThrowsException() {
            when(routineRepository.findById(2L)).thenReturn(Optional.of(templateRoutine));
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> routineService.adoptTemplate(2L, 99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario no encontrado");
        }

        @Test
        @DisplayName("✅ Adoptar plantilla vacía crea copia sin detalles")
        void adoptTemplate_EmptyTemplate_NoCopiedDetails() {
            when(routineRepository.findById(2L)).thenReturn(Optional.of(templateRoutine));
            when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
            when(routineRepository.save(any())).thenAnswer(inv -> {
                Routine r = inv.getArgument(0); r.setId(88L); return r;
            });
            when(detailRepository.findByRoutineId(2L)).thenReturn(List.of()); // sin detalles

            routineService.adoptTemplate(2L, 1L);

            verify(detailRepository, never()).save(any());
        }
    }
}