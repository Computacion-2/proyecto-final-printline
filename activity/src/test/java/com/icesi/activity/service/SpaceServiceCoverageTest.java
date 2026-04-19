package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.impl.PermissionServiceImpl;
import com.icesi.activity.service.impl.SpaceServiceImpl;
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
@DisplayName("SpaceServiceImpl – Coverage gap tests")
class SpaceServiceCoverageTest {

    @Mock private SpaceRepository spaceRepository;
    @InjectMocks private SpaceServiceImpl spaceService;

    private Space gym;

    @BeforeEach
    void setUp() {
        gym = new Space(); gym.setId(1L); gym.setSpaceName("Gimnasio");
        gym.setSpaceType("GIMNASIO"); gym.setSpaceLocation("Bloque A");
        gym.setIsActive(true); gym.setRequiresBooking(false);
    }

    // ── create — isActive already set ────────────────────────────────────────
    @Test @DisplayName("✅ create no sobreescribe isActive si ya está en false")
    void create_ExistingFalseActive_Preserved() {
        gym.setIsActive(false);
        when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Space result = spaceService.create(gym);

        assertThat(result.getIsActive()).isFalse();
    }

    @Test @DisplayName("✅ create no sobreescribe requiresBooking si ya está en true")
    void create_ExistingTrueRequiresBooking_Preserved() {
        gym.setRequiresBooking(true);
        when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Space result = spaceService.create(gym);

        assertThat(result.getRequiresBooking()).isTrue();
    }

    // ── update — each nullable field branch ──────────────────────────────────
    @Test @DisplayName("✅ update modifica todos los campos cuando vienen completos")
    void update_AllFields_Updated() {
        Space details = new Space();
        details.setSpaceName("Nuevo Nombre"); details.setSpaceType("SALON");
        details.setSpaceLocation("Bloque Z"); details.setCapacityNum(100);
        details.setEquipmentDesc("Colchonetas"); details.setIsActive(false);
        details.setRequiresBooking(true);

        when(spaceRepository.findById(1L)).thenReturn(Optional.of(gym));
        when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Space result = spaceService.update(1L, details);

        assertThat(result.getSpaceName()).isEqualTo("Nuevo Nombre");
        assertThat(result.getSpaceType()).isEqualTo("SALON");
        assertThat(result.getCapacityNum()).isEqualTo(100);
        assertThat(result.getEquipmentDesc()).isEqualTo("Colchonetas");
        assertThat(result.getIsActive()).isFalse();
        assertThat(result.getRequiresBooking()).isTrue();
    }

    @Test @DisplayName("✅ update con todos los campos null no cambia nada")
    void update_AllNull_NoChange() {
        Space details = new Space(); // everything null

        when(spaceRepository.findById(1L)).thenReturn(Optional.of(gym));
        when(spaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Space result = spaceService.update(1L, details);

        assertThat(result.getSpaceName()).isEqualTo("Gimnasio");
        assertThat(result.getIsActive()).isTrue();
    }

    // ── findById ──────────────────────────────────────────────────────────────
    @Test @DisplayName("✅ findById retorna Optional vacío si no existe")
    void findById_NotFound() {
        when(spaceRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(spaceService.findById(99L)).isEmpty();
    }

    // ── findAll ───────────────────────────────────────────────────────────────
    @Test @DisplayName("✅ findAll retorna todos los espacios")
    void findAll_ReturnsList() {
        when(spaceRepository.findAll()).thenReturn(List.of(gym));
        assertThat(spaceService.findAll()).hasSize(1);
    }

    // ── findByType — empty result ─────────────────────────────────────────────
    @Test @DisplayName("✅ findByType retorna vacío si ninguno coincide")
    void findByType_NoneMatch_Empty() {
        when(spaceRepository.findBySpaceType("GHOST")).thenReturn(List.of());
        assertThat(spaceService.findByType("GHOST")).isEmpty();
    }
}
