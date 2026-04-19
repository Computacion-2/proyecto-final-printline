package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.impl.PermissionServiceImpl;
import com.icesi.activity.service.impl.RecommendationServiceImpl;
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
@DisplayName("RecommendationServiceImpl – Coverage gap tests")
class RecommendationServiceCoverageTest {

    @Mock private RecommendationRepository recommendationRepository;
    @Mock private UserRepository           userRepository;

    @InjectMocks private RecommendationServiceImpl recommendationService;

    private User           trainer;
    private User           student;
    private Recommendation rec;

    @BeforeEach
    void setUp() {
        Role trainerRole = new Role(); trainerRole.setName("TRAINER"); trainerRole.setActive(true);
        UserRole ur = new UserRole();
        ur.setId(new UserRole.UserRoleId(10L, 2L));
        ur.setRole(trainerRole); ur.setIsActive(true);
        ur.setAssignedDate(LocalDateTime.now());

        trainer = new User(); trainer.setId(10L); trainer.setActive(true);
        trainer.setName("Coach"); trainer.setUserRoles(List.of(ur));

        student = new User(); student.setId(2L); student.setActive(true);
        student.setName("Student"); student.setUserRoles(new ArrayList<>());

        rec = new Recommendation(); rec.setId(1L);
        rec.setTrainer(trainer); rec.setUser(student);
        rec.setRecommendationTitle("Mejora cardio");
        rec.setRecommendationContent("Más cardio");
        rec.setRecommendationType("CARDIO");
        rec.setRecommendationDate(LocalDateTime.now());
        rec.setReadFlag(false);
    }

    // ── create —───────────────────────────────────────
    @Test @DisplayName("❌ create lanza excepción si el usuario no existe")
    void create_UserNotFound_Throws() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(trainer));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                recommendationService.create(new Recommendation(), 10L, 99L))
                .isInstanceOf(RuntimeException.class).hasMessage("Usuario no encontrado");
    }

    // ── update —─────────────────────────────────────────────
    @Test @DisplayName("❌ update con id inexistente lanza excepción")
    void update_NotFound_Throws() {
        when(recommendationRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> recommendationService.update(99L, new Recommendation()))
                .isInstanceOf(RuntimeException.class).hasMessage("Recomendación no encontrada");
    }

    @Test @DisplayName("✅ update con campos null no sobreescribe los existentes")
    void update_NullFields_KeepExisting() {
        Recommendation details = new Recommendation();

        when(recommendationRepository.findById(1L)).thenReturn(Optional.of(rec));
        when(recommendationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Recommendation result = recommendationService.update(1L, details);

        assertThat(result.getRecommendationTitle()).isEqualTo("Mejora cardio");
        assertThat(result.getRecommendationType()).isEqualTo("CARDIO");
    }

    // ── findAll ───────────────────────────────────────────────────────────────
    @Test @DisplayName("✅ findAll retorna todas las recomendaciones")
    void findAll_ReturnsList() {
        when(recommendationRepository.findAll()).thenReturn(List.of(rec));
        assertThat(recommendationService.findAll()).hasSize(1);
    }

    // ── findById ──────────────────────────────────────────────────────────────
    @Test @DisplayName("✅ findById retorna Optional presente")
    void findById_Found() {
        when(recommendationRepository.findById(1L)).thenReturn(Optional.of(rec));
        assertThat(recommendationService.findById(1L)).isPresent();
    }

    @Test @DisplayName("❌ findById retorna vacío si no existe")
    void findById_Empty() {
        when(recommendationRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(recommendationService.findById(99L)).isEmpty();
    }
}
