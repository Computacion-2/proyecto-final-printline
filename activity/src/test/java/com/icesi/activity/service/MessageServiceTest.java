package com.icesi.activity.service;

import com.icesi.activity.model.Message;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.MessageRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.impl.MessageServiceImpl;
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
@DisplayName("MessageServiceImpl – Tests unitarios")
class MessageServiceTest {

    @Mock private MessageRepository messageRepository;
    @Mock private UserRepository    userRepository;

    @InjectMocks
    private MessageServiceImpl messageService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private User    sender;
    private User    receiver;
    private Message msg1;
    private Message msg2;

    @BeforeEach
    void setUp() {
        sender   = new User(); sender.setId(1L);   sender.setName("Coach");   sender.setActive(true);
        receiver = new User(); receiver.setId(2L); receiver.setName("Student"); receiver.setActive(true);

        msg1 = new Message(); msg1.setId(1L);
        msg1.setSender(sender); msg1.setReceiver(receiver);
        msg1.setMessageContent("Hola, ¿cómo vas?");
        msg1.setSendDate(LocalDateTime.now().minusHours(2));
        msg1.setReadFlag(false);

        msg2 = new Message(); msg2.setId(2L);
        msg2.setSender(receiver); msg2.setReceiver(sender);
        msg2.setMessageContent("¡Bien, gracias!");
        msg2.setSendDate(LocalDateTime.now().minusHours(1));
        msg2.setReadFlag(true);
    }

    // send()
    @Nested @DisplayName("send()")
    class SendTests {

        @Test @DisplayName("✅ Envía mensaje correctamente")
        void send_Success() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(userRepository.findById(2L)).thenReturn(Optional.of(receiver));
            when(messageRepository.save(any())).thenAnswer(inv -> {
                Message m = inv.getArgument(0); m.setId(99L); return m;
            });

            Message result = messageService.send(1L, 2L, "Nuevo mensaje");

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getSender()).isEqualTo(sender);
            assertThat(result.getReceiver()).isEqualTo(receiver);
            assertThat(result.getReadFlag()).isFalse();
            assertThat(result.getSendDate()).isNotNull();
        }

        @Test @DisplayName("✅ El contenido se guarda sin espacios extra (trim)")
        void send_ContentTrimmed() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(userRepository.findById(2L)).thenReturn(Optional.of(receiver));
            when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Message result = messageService.send(1L, 2L, "  hola  ");
            assertThat(result.getMessageContent()).isEqualTo("hola");
        }

        @Test @DisplayName("❌ Contenido vacío lanza excepción")
        void send_EmptyContent_Throws() {
            assertThatThrownBy(() -> messageService.send(1L, 2L, "  "))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("vacío");
        }

        @Test @DisplayName("❌ Sender == receiver lanza excepción")
        void send_SameUser_Throws() {
            assertThatThrownBy(() -> messageService.send(1L, 1L, "Hola yo"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("ti mismo");
        }

        @Test @DisplayName("❌ Remitente no encontrado lanza excepción")
        void send_SenderNotFound_Throws() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> messageService.send(99L, 2L, "Hola"))
                    .isInstanceOf(RuntimeException.class).hasMessage("Remitente no encontrado");
        }

        @Test @DisplayName("❌ Destinatario no encontrado lanza excepción")
        void send_ReceiverNotFound_Throws() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> messageService.send(1L, 99L, "Hola"))
                    .isInstanceOf(RuntimeException.class).hasMessage("Destinatario no encontrado");
        }
    }

    // reply()
    @Nested @DisplayName("reply()")
    class ReplyTests {

        @Test @DisplayName("✅ El receptor original puede responder")
        void reply_ReceiverReplies_Success() {
            when(messageRepository.findById(1L)).thenReturn(Optional.of(msg1));
            // reply() calls send() internally
            when(userRepository.findById(2L)).thenReturn(Optional.of(receiver));
            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(messageRepository.save(any())).thenAnswer(inv -> {
                Message m = inv.getArgument(0); m.setId(10L); return m;
            });

            Message reply = messageService.reply(1L, 2L, "Respuesta");

            assertThat(reply.getParentMessage()).isEqualTo(msg1);
        }

        @Test @DisplayName("❌ Usuario no participante no puede responder")
        void reply_NonParticipant_Throws() {
            when(messageRepository.findById(1L)).thenReturn(Optional.of(msg1));
            // User id=99 is not sender (1) nor receiver (2)
            assertThatThrownBy(() -> messageService.reply(1L, 99L, "Intruso"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("no participas");
        }

        @Test @DisplayName("❌ Mensaje padre no encontrado lanza excepción")
        void reply_ParentNotFound_Throws() {
            when(messageRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> messageService.reply(99L, 1L, "Hola"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Mensaje original no encontrado");
        }
    }

    // markAsRead()
    @Nested @DisplayName("markAsRead()")
    class MarkAsReadTests {

        @Test @DisplayName("✅ Marca mensaje como leído con readDate")
        void markAsRead_Success() {
            when(messageRepository.findById(1L)).thenReturn(Optional.of(msg1));
            when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Message result = messageService.markAsRead(1L);
            assertThat(result.getReadFlag()).isTrue();
            assertThat(result.getReadDate()).isNotNull();
        }

        @Test @DisplayName("❌ Mensaje no encontrado lanza excepción")
        void markAsRead_NotFound() {
            when(messageRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> messageService.markAsRead(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Mensaje no encontrado");
        }
    }

    // CRUD & Queries
    @Nested @DisplayName("Consultas y CRUD")
    class QueryTests {

        @Test @DisplayName("✅ findBySender delega en repositorio")
        void findBySender() {
            when(messageRepository.findBySenderIdOrderBySendDateDesc(1L)).thenReturn(List.of(msg1));
            assertThat(messageService.findBySender(1L)).hasSize(1);
        }

        @Test @DisplayName("✅ findByReceiver delega en repositorio")
        void findByReceiver() {
            when(messageRepository.findByReceiverIdOrderBySendDateDesc(2L)).thenReturn(List.of(msg1));
            assertThat(messageService.findByReceiver(2L)).hasSize(1);
        }

        @Test @DisplayName("✅ findConversation devuelve mensajes de ambas direcciones")
        void findConversation() {
            when(messageRepository.findConversation(1L, 2L)).thenReturn(List.of(msg1, msg2));
            assertThat(messageService.findConversation(1L, 2L)).hasSize(2);
        }

        @Test @DisplayName("✅ findReplies delega en repositorio")
        void findReplies() {
            when(messageRepository.findByParentMessageId(1L)).thenReturn(List.of(msg2));
            assertThat(messageService.findReplies(1L)).hasSize(1);
        }

        @Test @DisplayName("✅ countUnread retorna no leídos del receptor")
        void countUnread() {
            when(messageRepository.countByReceiverIdAndReadFlagFalse(2L)).thenReturn(4L);
            assertThat(messageService.countUnread(2L)).isEqualTo(4L);
        }

        @Test @DisplayName("✅ findContactIds retorna IDs de contactos")
        void findContactIds() {
            when(messageRepository.findContactIds(1L)).thenReturn(List.of(2L, 3L));
            assertThat(messageService.findContactIds(1L)).containsExactly(2L, 3L);
        }

        @Test @DisplayName("✅ delete() elimina mensaje existente")
        void delete_Success() {
            when(messageRepository.existsById(1L)).thenReturn(true);
            doNothing().when(messageRepository).deleteById(1L);
            messageService.delete(1L);
            verify(messageRepository).deleteById(1L);
        }

        @Test @DisplayName("❌ delete() mensaje no encontrado lanza excepción")
        void delete_NotFound() {
            when(messageRepository.existsById(99L)).thenReturn(false);
            assertThatThrownBy(() -> messageService.delete(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Mensaje no encontrado");
        }
    }
}
