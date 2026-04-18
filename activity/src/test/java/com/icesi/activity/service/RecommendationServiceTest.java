package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.RecommendationRepository;
import com.icesi.activity.repository.UserRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecommendationServiceImpl – Tests unitarios")
class RecommendationServiceTest {

    @Mock private RecommendationRepository recommendationRepository;
    @Mock private UserRepository           userRepository;

    @InjectMocks
    private RecommendationServiceImpl recommendationService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private User           trainer;
    private User           student;
    private User           plainUser;
    private Recommendation unread;
    private Recommendation read;

    @BeforeEach
    void setUp() {
        Role trainerRole = new Role();
        trainerRole.setName("TRAINER"); trainerRole.setActive(true);
        UserRole ur = new UserRole();
        ur.setId(new UserRole.UserRoleId(10L, 2L));
        ur.setRole(trainerRole); ur.setIsActive(true);

        trainer = new User(); trainer.setId(10L); trainer.setName("Coach");
        trainer.setActive(true); trainer.setUserRoles(List.of(ur));

        student = new User(); student.setId(2L); student.setName("Est");
        student.setActive(true); student.setUserRoles(new ArrayList<>());

        plainUser = new User(); plainUser.setId(5L); plainUser.setName("Plain");
        plainUser.setActive(true); plainUser.setUserRoles(new ArrayList<>());

        unread = new Recommendation(); unread.setId(1L);
        unread.setTrainer(trainer); unread.setUser(student);
        unread.setRecommendationTitle("Mejora cardio");
        unread.setRecommendationContent("Aumenta 10 min de cardio");
        unread.setRecommendationType("CARDIO");
        unread.setRecommendationDate(LocalDateTime.now());
        unread.setReadFlag(false);

        read = new Recommendation(); read.setId(2L);
        read.setTrainer(trainer); read.setUser(student);
        read.setRecommendationTitle("Hidratación");
        read.setRecommendationContent("Toma 2L de agua diarios");
        read.setRecommendationType("GENERAL");
        read.setRecommendationDate(LocalDateTime.now().minusDays(3));
        read.setReadFlag(true); read.setReadDate(LocalDateTime.now().minusDays(2));
    }

    // create()
    @Nested @DisplayName("create()")
    class CreateTests {

        @Test @DisplayName("✅ Crea recomendación correctamente")
        void create_Success() {
            Recommendation input = new Recommendation();
            input.setRecommendationTitle("Fuerza"); input.setRecommendationContent("...");

            when(userRepository.findById(10L)).thenReturn(Optional.of(trainer));
            when(userRepository.findById(2L)).thenReturn(Optional.of(student));
            when(recommendationRepository.save(any())).thenAnswer(inv -> {
                Recommendation r = inv.getArgument(0); r.setId(99L); return r;
            });

            Recommendation result = recommendationService.create(input, 10L, 2L);

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getTrainer()).isEqualTo(trainer);
            assertThat(result.getUser()).isEqualTo(student);
            assertThat(result.getReadFlag()).isFalse();
            assertThat(result.getRecommendationDate()).isNotNull();
        }

        @Test @DisplayName("✅ Tipo GENERAL asignado por defecto si viene null/blank")
        void create_NullType_DefaultsGeneral() {
            Recommendation input = new Recommendation();
            input.setRecommendationTitle("T"); input.setRecommendationContent("C");

            when(userRepository.findById(10L)).thenReturn(Optional.of(trainer));
            when(userRepository.findById(2L)).thenReturn(Optional.of(student));
            when(recommendationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Recommendation result = recommendationService.create(input, 10L, 2L);
            assertThat(result.getRecommendationType()).isEqualTo("GENERAL");
        }

        @Test @DisplayName("❌ Usuario sin rol TRAINER lanza excepción")
        void create_NotATrainer_Throws() {
            when(userRepository.findById(5L)).thenReturn(Optional.of(plainUser));
            when(userRepository.findById(2L)).thenReturn(Optional.of(student));

            assertThatThrownBy(() -> recommendationService.create(new Recommendation(), 5L, 2L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Solo los entrenadores");
        }

        @Test @DisplayName("❌ Entrenador no encontrado lanza excepción")
        void create_TrainerNotFound() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> recommendationService.create(new Recommendation(), 99L, 2L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Entrenador no encontrado");
        }
    }

    // markAsRead()
    @Nested @DisplayName("markAsRead()")
    class MarkAsReadTests {

        @Test @DisplayName("✅ Marca como leída y asigna readDate")
        void markAsRead_Success() {
            when(recommendationRepository.findById(1L)).thenReturn(Optional.of(unread));
            when(recommendationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Recommendation result = recommendationService.markAsRead(1L);

            assertThat(result.getReadFlag()).isTrue();
            assertThat(result.getReadDate()).isNotNull();
        }

        @Test @DisplayName("❌ Recomendación no encontrada lanza excepción")
        void markAsRead_NotFound() {
            when(recommendationRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> recommendationService.markAsRead(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Recomendación no encontrada");
        }
    }

    // Queries
    @Nested @DisplayName("Consultas")
    class QueryTests {

        @Test @DisplayName("✅ findByUser retorna recomendaciones del usuario")
        void findByUser() {
            when(recommendationRepository.findByUserIdOrderByRecommendationDateDesc(2L))
                    .thenReturn(List.of(unread, read));
            assertThat(recommendationService.findByUser(2L)).hasSize(2);
        }

        @Test @DisplayName("✅ findByTrainer retorna enviadas por el entrenador")
        void findByTrainer() {
            when(recommendationRepository.findByTrainerIdOrderByRecommendationDateDesc(10L))
                    .thenReturn(List.of(unread));
            assertThat(recommendationService.findByTrainer(10L)).hasSize(1);
        }

        @Test @DisplayName("✅ findUnreadByUser retorna solo no leídas")
        void findUnreadByUser() {
            when(recommendationRepository.findByUserIdAndReadFlagFalse(2L))
                    .thenReturn(List.of(unread));
            List<Recommendation> result = recommendationService.findUnreadByUser(2L);
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getReadFlag()).isFalse();
        }

        @Test @DisplayName("✅ countUnreadByUser retorna conteo correcto")
        void countUnread() {
            when(recommendationRepository.countByUserIdAndReadFlagFalse(2L)).thenReturn(3L);
            assertThat(recommendationService.countUnreadByUser(2L)).isEqualTo(3L);
        }
    }

    // update() / delete()
    @Test @DisplayName("✅ update() modifica campos editables")
    void update_Success() {
        Recommendation details = new Recommendation();
        details.setRecommendationTitle("Nuevo título"); details.setRecommendationContent("Nuevo contenido");
        when(recommendationRepository.findById(1L)).thenReturn(Optional.of(unread));
        when(recommendationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Recommendation result = recommendationService.update(1L, details);
        assertThat(result.getRecommendationTitle()).isEqualTo("Nuevo título");
    }

    @Test @DisplayName("❌ delete() con id inexistente lanza excepción")
    void delete_NotFound() {
        when(recommendationRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> recommendationService.delete(99L))
                .isInstanceOf(RuntimeException.class).hasMessage("Recomendación no encontrada");
    }

    @Test @DisplayName("✅ delete() elimina correctamente")
    void delete_Success() {
        when(recommendationRepository.existsById(1L)).thenReturn(true);
        doNothing().when(recommendationRepository).deleteById(1L);
        recommendationService.delete(1L);
        verify(recommendationRepository).deleteById(1L);
    }
}
