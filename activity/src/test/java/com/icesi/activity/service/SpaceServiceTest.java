package com.icesi.activity.service;

import com.icesi.activity.model.Space;
import com.icesi.activity.repository.SpaceRepository;
import com.icesi.activity.service.impl.SpaceServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpaceServiceImpl – Tests unitarios")
class SpaceServiceTest {

    @Mock private SpaceRepository spaceRepository;

    @InjectMocks
    private SpaceServiceImpl spaceService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private Space gym;
    private Space yogaRoom;
    private Space inactiveSpace;

    @BeforeEach
    void setUp() {
        gym = new Space(); gym.setId(1L);
        gym.setSpaceName("Gimnasio Principal"); gym.setSpaceType("GIMNASIO");
        gym.setSpaceLocation("Bloque A"); gym.setCapacityNum(50);
        gym.setOpeningTime(LocalTime.of(6, 0)); gym.setClosingTime(LocalTime.of(22, 0));
        gym.setIsActive(true); gym.setRequiresBooking(false);

        yogaRoom = new Space(); yogaRoom.setId(2L);
        yogaRoom.setSpaceName("Sala de Yoga"); yogaRoom.setSpaceType("SALON");
        yogaRoom.setSpaceLocation("Bloque B"); yogaRoom.setCapacityNum(20);
        yogaRoom.setIsActive(true); yogaRoom.setRequiresBooking(true);

        inactiveSpace = new Space(); inactiveSpace.setId(3L);
        inactiveSpace.setSpaceName("Cancha vieja"); inactiveSpace.setSpaceType("CANCHA");
        inactiveSpace.setSpaceLocation("Exterior"); inactiveSpace.setIsActive(false);
        inactiveSpace.setRequiresBooking(false);
    }

    // create()
    @Nested @DisplayName("create()")
    class CreateTests {

        @Test @DisplayName("✅ Crea espacio con valores por defecto")
        void create_SetsDefaults() {
            Space input = new Space();
            input.setSpaceName("Nuevo"); input.setSpaceType("SALON");
            input.setSpaceLocation("Bloque C");
            // isActive and requiresBooking are null

            when(spaceRepository.save(any())).thenAnswer(inv -> {
                Space s = inv.getArgument(0); s.setId(10L); return s;
            });

            Space result = spaceService.create(input);

            assertThat(result.getId()).isEqualTo(10L);
            assertThat(result.getIsActive()).isTrue();
            assertThat(result.getRequiresBooking()).isFalse();
        }

        @Test @DisplayName("✅ No sobreescribe isActive si ya viene asignado")
        void create_ExistingActive_Preserved() {
            Space input = new Space();
            input.setSpaceName("N"); input.setSpaceType("T"); input.setSpaceLocation("L");
            input.setIsActive(false);

            when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Space result = spaceService.create(input);
            assertThat(result.getIsActive()).isFalse();
        }
    }

    // update()
    @Nested @DisplayName("update()")
    class UpdateTests {

        @Test @DisplayName("✅ Actualiza campos correctamente")
        void update_Success() {
            Space details = new Space();
            details.setSpaceName("Gimnasio Renovado"); details.setCapacityNum(60);
            details.setOpeningTime(LocalTime.of(5, 0));

            when(spaceRepository.findById(1L)).thenReturn(Optional.of(gym));
            when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Space result = spaceService.update(1L, details);

            assertThat(result.getSpaceName()).isEqualTo("Gimnasio Renovado");
            assertThat(result.getCapacityNum()).isEqualTo(60);
            assertThat(result.getOpeningTime()).isEqualTo(LocalTime.of(5, 0));
        }

        @Test @DisplayName("✅ Campos null no sobreescriben valores existentes")
        void update_NullFields_KeepExisting() {
            Space details = new Space(); // todo null

            when(spaceRepository.findById(1L)).thenReturn(Optional.of(gym));
            when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Space result = spaceService.update(1L, details);
            assertThat(result.getSpaceName()).isEqualTo("Gimnasio Principal");
        }

        @Test @DisplayName("❌ Espacio no encontrado lanza excepción")
        void update_NotFound() {
            when(spaceRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> spaceService.update(99L, new Space()))
                    .isInstanceOf(RuntimeException.class).hasMessage("Espacio no encontrado");
        }
    }

    // delete() — soft
    @Nested @DisplayName("delete()")
    class DeleteTests {

        @Test @DisplayName("✅ Soft-delete pone isActive=false")
        void delete_SetsInactive() {
            when(spaceRepository.findById(1L)).thenReturn(Optional.of(gym));
            when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            spaceService.delete(1L);

            assertThat(gym.getIsActive()).isFalse();
            verify(spaceRepository).save(gym);
        }

        @Test @DisplayName("❌ Espacio no encontrado lanza excepción")
        void delete_NotFound() {
            when(spaceRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> spaceService.delete(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Espacio no encontrado");
        }
    }

    // Queries
    @Nested @DisplayName("Consultas")
    class QueryTests {

        @Test @DisplayName("✅ findById retorna espacio existente")
        void findById_Found() {
            when(spaceRepository.findById(1L)).thenReturn(Optional.of(gym));
            assertThat(spaceService.findById(1L)).isPresent();
        }

        @Test @DisplayName("✅ findAll retorna todos los espacios")
        void findAll() {
            when(spaceRepository.findAll()).thenReturn(List.of(gym, yogaRoom, inactiveSpace));
            assertThat(spaceService.findAll()).hasSize(3);
        }

        @Test @DisplayName("✅ findActive retorna solo activos")
        void findActive() {
            when(spaceRepository.findByIsActiveTrue()).thenReturn(List.of(gym, yogaRoom));
            List<Space> result = spaceService.findActive();
            assertThat(result).hasSize(2).allMatch(Space::getIsActive);
        }

        @Test @DisplayName("✅ findByType filtra por tipo")
        void findByType() {
            when(spaceRepository.findBySpaceType("GIMNASIO")).thenReturn(List.of(gym));
            assertThat(spaceService.findByType("GIMNASIO")).hasSize(1);
        }

        @Test @DisplayName("✅ findOpenAccess retorna espacios activos sin reserva")
        void findOpenAccess() {
            when(spaceRepository.findByRequiresBookingFalseAndIsActiveTrue())
                    .thenReturn(List.of(gym));
            List<Space> result = spaceService.findOpenAccess();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRequiresBooking()).isFalse();
        }
    }
}