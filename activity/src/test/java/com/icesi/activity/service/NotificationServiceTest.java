package com.icesi.activity.service;

import com.icesi.activity.model.Notification;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.NotificationRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationServiceImpl – Tests unitarios")
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository         userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private User         recipient;
    private User         senderUser;
    private Notification unread;
    private Notification read;

    @BeforeEach
    void setUp() {
        recipient  = new User(); recipient.setId(1L);  recipient.setName("Usuario"); recipient.setActive(true);
        senderUser = new User(); senderUser.setId(2L); senderUser.setName("Admin");  senderUser.setActive(true);

        unread = new Notification(); unread.setId(1L);
        unread.setRecipient(recipient); unread.setSender(senderUser);
        unread.setNotificationType("ALERT"); unread.setNotificationTitle("Nuevo evento");
        unread.setNotificationContent("Se abrió yoga"); unread.setPriorityLevel("HIGH");
        unread.setSendDate(LocalDateTime.now()); unread.setReadFlag(false);

        read = new Notification(); read.setId(2L);
        read.setRecipient(recipient);
        read.setNotificationType("SYSTEM"); read.setNotificationTitle("Bienvenido");
        read.setNotificationContent("..."); read.setPriorityLevel("MEDIUM");
        read.setSendDate(LocalDateTime.now().minusDays(1));
        read.setReadFlag(true); read.setReadDate(LocalDateTime.now().minusDays(1).plusHours(1));
    }

    // send()
    @Nested @DisplayName("send()")
    class SendTests {

        @Test @DisplayName("✅ Envía notificación con remitente correctamente")
        void send_WithSender_Success() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(recipient));
            when(userRepository.findById(2L)).thenReturn(Optional.of(senderUser));
            when(notificationRepository.save(any())).thenAnswer(inv -> {
                Notification n = inv.getArgument(0); n.setId(99L); return n;
            });

            Notification result = notificationService.send(1L, 2L, "ALERT",
                    "Título", "Contenido", "HIGH");

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getRecipient()).isEqualTo(recipient);
            assertThat(result.getSender()).isEqualTo(senderUser);
            assertThat(result.getReadFlag()).isFalse();
            assertThat(result.getPriorityLevel()).isEqualTo("HIGH");
        }

        @Test @DisplayName("✅ Envía notificación sin remitente (sistema)")
        void send_NoSender_Success() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(recipient));
            when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Notification result = notificationService.send(1L, null, "SYSTEM",
                    "Título", "Contenido", "MEDIUM");

            assertThat(result.getSender()).isNull();
        }

        @Test @DisplayName("✅ Tipo y prioridad default cuando vienen null")
        void send_NullTypeAndPriority_Defaults() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(recipient));
            when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Notification result = notificationService.send(1L, null, null, "T", "C", null);

            assertThat(result.getNotificationType()).isEqualTo("GENERAL");
            assertThat(result.getPriorityLevel()).isEqualTo("MEDIUM");
        }

        @Test @DisplayName("❌ Destinatario no encontrado lanza excepción")
        void send_RecipientNotFound() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> notificationService.send(99L, null, "X", "T", "C", "M"))
                    .isInstanceOf(RuntimeException.class).hasMessage("Destinatario no encontrado");
        }
    }

    // sendSystem()
    @Test @DisplayName("✅ sendSystem() genera notificación de tipo SYSTEM")
    void sendSystem_UsesSystemType() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(recipient));
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Notification result = notificationService.sendSystem(1L, "Bienvenido", "Hola");

        assertThat(result.getNotificationType()).isEqualTo("SYSTEM");
        assertThat(result.getSender()).isNull();
    }

    // broadcastToAll()
    @Nested @DisplayName("broadcastToAll()")
    class BroadcastTests {

        @Test @DisplayName("✅ Envía a todos los usuarios activos")
        void broadcast_ActiveUsersOnly() {
            User inactive = new User(); inactive.setId(9L); inactive.setActive(false);
            when(userRepository.findAll()).thenReturn(List.of(recipient, senderUser, inactive));
            when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            notificationService.broadcastToAll("EVENT", "Nuevo", "Evento abierto", "HIGH");

            // Only 2 active users should receive
            verify(notificationRepository, times(2)).save(any(Notification.class));
        }

        @Test @DisplayName("✅ No envía nada si no hay usuarios activos")
        void broadcast_NoActiveUsers() {
            when(userRepository.findAll()).thenReturn(List.of());
            notificationService.broadcastToAll("X", "T", "C", "M");
            verify(notificationRepository, never()).save(any());
        }
    }

    // markAsRead() / markAllAsRead()
    @Nested @DisplayName("markAsRead() / markAllAsRead()")
    class MarkReadTests {

        @Test @DisplayName("✅ markAsRead actualiza flag y fecha")
        void markAsRead_Success() {
            when(notificationRepository.findById(1L)).thenReturn(Optional.of(unread));
            when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Notification result = notificationService.markAsRead(1L);
            assertThat(result.getReadFlag()).isTrue();
            assertThat(result.getReadDate()).isNotNull();
        }

        @Test @DisplayName("❌ markAsRead con id inexistente lanza excepción")
        void markAsRead_NotFound() {
            when(notificationRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> notificationService.markAsRead(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Notificación no encontrada");
        }

        @Test @DisplayName("✅ markAllAsRead marca todas las no leídas del usuario")
        void markAllAsRead_Success() {
            when(notificationRepository.findByRecipientIdAndReadFlagFalseOrderBySendDateDesc(1L))
                    .thenReturn(List.of(unread));
            when(notificationRepository.saveAll(anyList())).thenReturn(List.of(unread));

            notificationService.markAllAsRead(1L);

            assertThat(unread.getReadFlag()).isTrue();
            verify(notificationRepository).saveAll(anyList());
        }

        @Test @DisplayName("✅ markAllAsRead no hace nada si no hay no leídas")
        void markAllAsRead_NoneUnread_NoSave() {
            when(notificationRepository.findByRecipientIdAndReadFlagFalseOrderBySendDateDesc(1L))
                    .thenReturn(List.of());
            notificationService.markAllAsRead(1L);
            verify(notificationRepository).saveAll(anyList());
        }
    }

    // Queries / CRUD
    @Nested @DisplayName("Consultas y CRUD")
    class QueryTests {

        @Test @DisplayName("✅ findByRecipient retorna lista de notificaciones")
        void findByRecipient() {
            when(notificationRepository.findByRecipientIdOrderBySendDateDesc(1L))
                    .thenReturn(List.of(unread, read));
            assertThat(notificationService.findByRecipient(1L)).hasSize(2);
        }

        @Test @DisplayName("✅ findUnreadByRecipient filtra no leídas")
        void findUnread() {
            when(notificationRepository.findByRecipientIdAndReadFlagFalseOrderBySendDateDesc(1L))
                    .thenReturn(List.of(unread));
            List<Notification> result = notificationService.findUnreadByRecipient(1L);
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getReadFlag()).isFalse();
        }

        @Test @DisplayName("✅ countUnread delega en repositorio")
        void countUnread() {
            when(notificationRepository.countByRecipientIdAndReadFlagFalse(1L)).thenReturn(5L);
            assertThat(notificationService.countUnread(1L)).isEqualTo(5L);
        }

        @Test @DisplayName("✅ findAll retorna lista completa")
        void findAll() {
            when(notificationRepository.findAll()).thenReturn(List.of(unread, read));
            assertThat(notificationService.findAll()).hasSize(2);
        }

        @Test @DisplayName("✅ delete() elimina notificación existente")
        void delete_Success() {
            when(notificationRepository.existsById(1L)).thenReturn(true);
            doNothing().when(notificationRepository).deleteById(1L);
            notificationService.delete(1L);
            verify(notificationRepository).deleteById(1L);
        }

        @Test @DisplayName("❌ delete() id inexistente lanza excepción")
        void delete_NotFound() {
            when(notificationRepository.existsById(99L)).thenReturn(false);
            assertThatThrownBy(() -> notificationService.delete(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Notificación no encontrada");
        }
    }
}