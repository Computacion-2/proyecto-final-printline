package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.impl.EventServiceImpl;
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
@DisplayName("EventServiceImpl – Tests unitarios")
class EventServiceTest {

    @Mock private EventRepository            eventRepository;
    @Mock private EventRegistrationRepository registrationRepository;
    @Mock private UserRepository             userRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    private User  organizer;
    private User  attendee;
    private Event activeEvent;
    private Event fullEvent;
    private Event cancelledEvent;

    @BeforeEach
    void setUp() {
        organizer = new User();
        organizer.setId(1L);
        organizer.setName("Entrenador");
        organizer.setEmail("trainer@icesi.edu.co");
        organizer.setActive(true);

        attendee = new User();
        attendee.setId(2L);
        attendee.setName("Estudiante");
        attendee.setEmail("student@icesi.edu.co");
        attendee.setActive(true);

        activeEvent = new Event();
        activeEvent.setId(1L);
        activeEvent.setEventName("Clase de Yoga");
        activeEvent.setEventDesc("Clase relajante");
        activeEvent.setEventType("CLASE");
        activeEvent.setEventDate(LocalDateTime.now().plusDays(3));
        activeEvent.setDurationMinutes(60);
        activeEvent.setMaxCapacity(10);
        activeEvent.setCurrentEnrolled(3);
        activeEvent.setEventStatus("ACTIVO");
        activeEvent.setRequiresRegistration(true);
        activeEvent.setCreationDate(LocalDateTime.now());
        activeEvent.setCreatedBy(organizer);
        activeEvent.setRegistrations(new ArrayList<>());

        fullEvent = new Event();
        fullEvent.setId(2L);
        fullEvent.setEventName("Torneo de Fútbol");
        fullEvent.setEventType("TORNEO");
        fullEvent.setEventDate(LocalDateTime.now().plusDays(7));
        fullEvent.setDurationMinutes(120);
        fullEvent.setMaxCapacity(5);
        fullEvent.setCurrentEnrolled(5);   // ya lleno
        fullEvent.setEventStatus("COMPLETO");
        fullEvent.setCreationDate(LocalDateTime.now());
        fullEvent.setCreatedBy(organizer);
        fullEvent.setRegistrations(new ArrayList<>());

        cancelledEvent = new Event();
        cancelledEvent.setId(3L);
        cancelledEvent.setEventName("Taller cancelado");
        cancelledEvent.setEventType("TALLER");
        cancelledEvent.setEventDate(LocalDateTime.now().minusDays(1));
        cancelledEvent.setDurationMinutes(90);
        cancelledEvent.setMaxCapacity(20);
        cancelledEvent.setCurrentEnrolled(0);
        cancelledEvent.setEventStatus("CANCELADO");
        cancelledEvent.setCreationDate(LocalDateTime.now().minusDays(5));
        cancelledEvent.setCreatedBy(organizer);
        cancelledEvent.setRegistrations(new ArrayList<>());
    }

    // =========================================================================
    // CREATE
    // =========================================================================
    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("✅ Crea evento correctamente y establece valores por defecto")
        void create_Success() {
            Event input = new Event();
            input.setEventName("Nuevo Taller");
            input.setEventType("TALLER");
            input.setEventDesc("Descripción");
            input.setEventDate(LocalDateTime.now().plusDays(5));
            input.setDurationMinutes(90);

            when(userRepository.findById(1L)).thenReturn(Optional.of(organizer));
            when(eventRepository.save(any(Event.class))).thenAnswer(inv -> {
                Event e = inv.getArgument(0); e.setId(10L); return e;
            });

            Event result = eventService.create(input, 1L);

            assertThat(result.getId()).isEqualTo(10L);
            assertThat(result.getCreatedBy()).isEqualTo(organizer);
            assertThat(result.getCreationDate()).isNotNull();
            assertThat(result.getEventStatus()).isEqualTo("ACTIVO");
            assertThat(result.getCurrentEnrolled()).isEqualTo(0);
            assertThat(result.getRequiresRegistration()).isTrue();

            verify(userRepository).findById(1L);
            verify(eventRepository).save(input);
        }

        @Test
        @DisplayName("✅ No sobreescribe eventStatus si ya viene asignado")
        void create_StatusAlreadySet_KeepsIt() {
            Event input = new Event();
            input.setEventStatus("COMPLETO");
            input.setEventName("Evento"); input.setEventType("OTRO");
            input.setEventDesc("desc"); input.setEventDate(LocalDateTime.now().plusDays(1));
            input.setDurationMinutes(30);

            when(userRepository.findById(1L)).thenReturn(Optional.of(organizer));
            when(eventRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Event result = eventService.create(input, 1L);

            assertThat(result.getEventStatus()).isEqualTo("COMPLETO");
        }

        @Test
        @DisplayName("❌ Lanza excepción si el organizador no existe")
        void create_OrganizerNotFound_ThrowsException() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> eventService.create(new Event(), 99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario no encontrado");

            verify(eventRepository, never()).save(any());
        }
    }

    // =========================================================================
    // UPDATE
    // =========================================================================
    @Nested
    @DisplayName("update()")
    class UpdateTests {

        @Test
        @DisplayName("✅ Actualiza los campos del evento correctamente")
        void update_Success() {
            Event details = new Event();
            details.setEventName("Clase de Yoga Avanzada");
            details.setEventDesc("Nueva descripción");
            details.setEventType("CLASE");
            details.setEventDate(LocalDateTime.now().plusDays(10));
            details.setDurationMinutes(75);
            details.setMaxCapacity(15);
            details.setEventStatus("ACTIVO");
            details.setRequiresRegistration(false);

            when(eventRepository.findById(1L)).thenReturn(Optional.of(activeEvent));
            when(eventRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Event result = eventService.update(1L, details);

            assertThat(result.getEventName()).isEqualTo("Clase de Yoga Avanzada");
            assertThat(result.getDurationMinutes()).isEqualTo(75);
            assertThat(result.getMaxCapacity()).isEqualTo(15);
            assertThat(result.getRequiresRegistration()).isFalse();

            verify(eventRepository).findById(1L);
            verify(eventRepository).save(activeEvent);
        }

        @Test
        @DisplayName("❌ Lanza excepción si el evento no existe")
        void update_NotFound_ThrowsException() {
            when(eventRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> eventService.update(99L, new Event()))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Evento no encontrado");

            verify(eventRepository, never()).save(any());
        }
    }

    // =========================================================================
    // READ
    // =========================================================================
    @Nested
    @DisplayName("Consultas (findById / findAll / findUpcoming / findByType / findBySpace)")
    class ReadTests {

        @Test
        @DisplayName("✅ findById retorna evento existente")
        void findById_Found() {
            when(eventRepository.findById(1L)).thenReturn(Optional.of(activeEvent));

            Optional<Event> result = eventService.findById(1L);

            assertThat(result).isPresent();
            assertThat(result.get().getEventName()).isEqualTo("Clase de Yoga");
        }

        @Test
        @DisplayName("❌ findById retorna vacío si no existe")
        void findById_NotFound() {
            when(eventRepository.findById(99L)).thenReturn(Optional.empty());

            assertThat(eventService.findById(99L)).isEmpty();
        }

        @Test
        @DisplayName("✅ findAll retorna todos los eventos")
        void findAll_ReturnsList() {
            when(eventRepository.findAll()).thenReturn(List.of(activeEvent, fullEvent, cancelledEvent));

            List<Event> result = eventService.findAll();

            assertThat(result).hasSize(3);
        }

        @Test
        @DisplayName("✅ findUpcoming delega en findByEventDateAfter con fecha actual")
        void findUpcoming_DelegatesToRepository() {
            when(eventRepository.findByEventDateAfter(any(LocalDateTime.class)))
                    .thenReturn(List.of(activeEvent, fullEvent));

            List<Event> result = eventService.findUpcoming();

            assertThat(result).hasSize(2);
            verify(eventRepository).findByEventDateAfter(any(LocalDateTime.class));
        }

        @Test
        @DisplayName("✅ findByType filtra eventos por tipo")
        void findByType_FiltersByType() {
            when(eventRepository.findByEventType("CLASE")).thenReturn(List.of(activeEvent));

            List<Event> result = eventService.findByType("CLASE");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getEventType()).isEqualTo("CLASE");
        }

        @Test
        @DisplayName("✅ findBySpace delega en repositorio con spaceId")
        void findBySpace_DelegatesToRepository() {
            when(eventRepository.findBySpaceId(5L)).thenReturn(List.of(activeEvent));

            List<Event> result = eventService.findBySpace(5L);

            assertThat(result).hasSize(1);
            verify(eventRepository).findBySpaceId(5L);
        }
    }

    // =========================================================================
    // DELETE (soft – cambia status a CANCELADO)
    // =========================================================================
    @Nested
    @DisplayName("delete()")
    class DeleteTests {

        @Test
        @DisplayName("✅ Soft-delete: eventStatus se pone CANCELADO")
        void delete_SetsStatusCancelado() {
            when(eventRepository.findById(1L)).thenReturn(Optional.of(activeEvent));
            when(eventRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            eventService.delete(1L);

            assertThat(activeEvent.getEventStatus()).isEqualTo("CANCELADO");
            verify(eventRepository).save(activeEvent);
        }

        @Test
        @DisplayName("❌ Lanza excepción si el evento a cancelar no existe")
        void delete_NotFound_ThrowsException() {
            when(eventRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> eventService.delete(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Evento no encontrado");

            verify(eventRepository, never()).save(any());
        }
    }

    // =========================================================================
    // REGISTER
    // =========================================================================
    @Nested
    @DisplayName("register()")
    class RegisterTests {

        @Test
        @DisplayName("✅ Registro exitoso incrementa currentEnrolled")
        void register_Success() {
            int before = activeEvent.getCurrentEnrolled(); // 3

            when(eventRepository.findById(1L)).thenReturn(Optional.of(activeEvent));
            when(userRepository.findById(2L)).thenReturn(Optional.of(attendee));
            when(registrationRepository.findAll()).thenReturn(List.of()); // sin registros previos
            when(registrationRepository.save(any(EventRegistration.class))).thenAnswer(inv -> inv.getArgument(0));
            when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

            EventRegistration reg = eventService.register(1L, 2L);

            assertThat(reg).isNotNull();
            assertThat(reg.getEvent()).isEqualTo(activeEvent);
            assertThat(reg.getUser()).isEqualTo(attendee);
            assertThat(reg.getCancelledFlag()).isFalse();
            assertThat(activeEvent.getCurrentEnrolled()).isEqualTo(before + 1);

            verify(eventRepository).save(activeEvent);
            verify(registrationRepository).save(any(EventRegistration.class));
        }

        @Test
        @DisplayName("❌ Lanza excepción si no hay cupos disponibles")
        void register_NoCapacity_ThrowsException() {
            when(eventRepository.findById(2L)).thenReturn(Optional.of(fullEvent)); // maxCapacity=5, enrolled=5
            when(userRepository.findById(2L)).thenReturn(Optional.of(attendee));

            assertThatThrownBy(() -> eventService.register(2L, 2L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("El evento no tiene cupos disponibles");

            verify(eventRepository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Lanza excepción si el usuario ya está registrado")
        void register_AlreadyRegistered_ThrowsException() {
            EventRegistration existing = new EventRegistration();
            existing.setEvent(activeEvent);
            existing.setUser(attendee);
            existing.setCancelledFlag(false);

            when(eventRepository.findById(1L)).thenReturn(Optional.of(activeEvent));
            when(userRepository.findById(2L)).thenReturn(Optional.of(attendee));
            when(registrationRepository.findAll()).thenReturn(List.of(existing));

            assertThatThrownBy(() -> eventService.register(1L, 2L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Ya estás registrado en este evento");

            verify(registrationRepository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Lanza excepción si el evento no existe")
        void register_EventNotFound_ThrowsException() {
            when(eventRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> eventService.register(99L, 2L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Evento no encontrado");
        }

        @Test
        @DisplayName("❌ Lanza excepción si el usuario no existe")
        void register_UserNotFound_ThrowsException() {
            when(eventRepository.findById(1L)).thenReturn(Optional.of(activeEvent));
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> eventService.register(1L, 99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario no encontrado");
        }

        @Test
        @DisplayName("✅ Usuario puede volver a registrarse si canceló previamente")
        void register_PreviouslyCancelled_Allowed() {
            EventRegistration cancelled = new EventRegistration();
            cancelled.setEvent(activeEvent);
            cancelled.setUser(attendee);
            cancelled.setCancelledFlag(true); // cancelado → no cuenta como activo

            when(eventRepository.findById(1L)).thenReturn(Optional.of(activeEvent));
            when(userRepository.findById(2L)).thenReturn(Optional.of(attendee));
            when(registrationRepository.findAll()).thenReturn(List.of(cancelled));
            when(registrationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(eventRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            EventRegistration reg = eventService.register(1L, 2L);

            assertThat(reg).isNotNull();
            assertThat(reg.getCancelledFlag()).isFalse();
        }
    }

    // =========================================================================
    // CANCEL REGISTRATION
    // =========================================================================
    @Nested
    @DisplayName("cancelRegistration()")
    class CancelRegistrationTests {

        @Test
        @DisplayName("✅ Cancelación exitosa: marca cancelledFlag y reduce enrolled")
        void cancelRegistration_Success() {
            EventRegistration reg = new EventRegistration();
            reg.setId(1L);
            reg.setEvent(activeEvent);
            reg.setUser(attendee);
            reg.setCancelledFlag(false);

            int before = activeEvent.getCurrentEnrolled(); // 3

            when(registrationRepository.findAll()).thenReturn(List.of(reg));
            when(registrationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(eventRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            eventService.cancelRegistration(1L, 2L);

            assertThat(reg.getCancelledFlag()).isTrue();
            assertThat(reg.getCancellationDate()).isNotNull();
            assertThat(activeEvent.getCurrentEnrolled()).isEqualTo(before - 1);

            verify(registrationRepository).save(reg);
            verify(eventRepository).save(activeEvent);
        }

        @Test
        @DisplayName("❌ Lanza excepción si no hay registro activo para cancelar")
        void cancelRegistration_NoActiveRegistration_ThrowsException() {
            when(registrationRepository.findAll()).thenReturn(List.of());

            assertThatThrownBy(() -> eventService.cancelRegistration(1L, 2L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("No tienes registro activo para este evento");
        }
    }

    // =========================================================================
    // HELPER QUERIES
    // =========================================================================
    @Nested
    @DisplayName("isRegistered() / getRegistrations() / findRegisteredByUser()")
    class HelperQueryTests {

        @Test
        @DisplayName("✅ isRegistered retorna true si hay registro activo")
        void isRegistered_ActiveRegistration_ReturnsTrue() {
            EventRegistration reg = new EventRegistration();
            reg.setEvent(activeEvent);
            reg.setUser(attendee);
            reg.setCancelledFlag(false);

            when(registrationRepository.findAll()).thenReturn(List.of(reg));

            boolean result = eventService.isRegistered(1L, 2L);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("❌ isRegistered retorna false si el registro está cancelado")
        void isRegistered_CancelledRegistration_ReturnsFalse() {
            EventRegistration reg = new EventRegistration();
            reg.setEvent(activeEvent);
            reg.setUser(attendee);
            reg.setCancelledFlag(true);

            when(registrationRepository.findAll()).thenReturn(List.of(reg));

            boolean result = eventService.isRegistered(1L, 2L);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("❌ isRegistered retorna false si no hay registros")
        void isRegistered_NoRegistrations_ReturnsFalse() {
            when(registrationRepository.findAll()).thenReturn(List.of());

            assertThat(eventService.isRegistered(1L, 2L)).isFalse();
        }

        @Test
        @DisplayName("✅ getRegistrations retorna todos los registros del evento")
        void getRegistrations_ReturnsList() {
            EventRegistration r1 = new EventRegistration(); r1.setEvent(activeEvent); r1.setUser(attendee); r1.setCancelledFlag(false);
            EventRegistration r2 = new EventRegistration(); r2.setEvent(activeEvent); r2.setUser(organizer); r2.setCancelledFlag(true);
            // otro evento (no debe aparecer)
            EventRegistration r3 = new EventRegistration(); r3.setEvent(fullEvent); r3.setUser(attendee); r3.setCancelledFlag(false);

            when(registrationRepository.findAll()).thenReturn(List.of(r1, r2, r3));

            List<EventRegistration> result = eventService.getRegistrations(1L);

            assertThat(result).hasSize(2); // solo los del evento 1
        }

        @Test
        @DisplayName("✅ findRegisteredByUser retorna eventos activos del usuario")
        void findRegisteredByUser_ActiveOnly() {
            EventRegistration active   = new EventRegistration(); active.setUser(attendee); active.setEvent(activeEvent); active.setCancelledFlag(false);
            EventRegistration cancelled = new EventRegistration(); cancelled.setUser(attendee); cancelled.setEvent(fullEvent);  cancelled.setCancelledFlag(true);

            when(registrationRepository.findAll()).thenReturn(List.of(active, cancelled));

            List<Event> result = eventService.findRegisteredByUser(2L);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getEventName()).isEqualTo("Clase de Yoga");
        }
    }
}