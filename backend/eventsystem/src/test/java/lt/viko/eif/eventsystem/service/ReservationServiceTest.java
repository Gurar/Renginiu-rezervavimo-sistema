package lt.viko.eif.eventsystem.service;

import lt.viko.eif.eventsystem.client.TicketmasterClient;
import lt.viko.eif.eventsystem.client.response.DateResponse;
import lt.viko.eif.eventsystem.client.response.StartResponse;
import lt.viko.eif.eventsystem.client.response.TicketmasterEvent;
import lt.viko.eif.eventsystem.db.EventRepository;
import lt.viko.eif.eventsystem.db.ReservationRepository;
import lt.viko.eif.eventsystem.exception.CustomException;
import lt.viko.eif.eventsystem.model.Event;
import lt.viko.eif.eventsystem.model.Reservation;
import lt.viko.eif.eventsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    private static final String EVENT_ID = "evt-1";

    @Mock private ReservationRepository reservationRepository;
    @Mock private EventRepository eventRepository;
    @Mock private TicketmasterClient ticketmasterClient;

    @InjectMocks private ReservationService reservationService;

    private final User user = new User("Jonas", "Jonaitis", "jonas@test.com");

    @BeforeEach
    void setUp() {
        lenient().when(eventRepository.save(any(Event.class))).thenAnswer(i -> i.getArgument(0));
        lenient().when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void shouldCreateLocalEventWhenReservingFirstTime() {
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.empty());

        Reservation reservation = reservationService.eventReservation(EVENT_ID, user);

        Event event = reservation.getEvent();
        assertThat(event.getExternalEventId()).isEqualTo(EVENT_ID);
        assertThat(event.getTitle()).isEqualTo("Rock Concert");
        assertThat(event.getTotalSeats()).isEqualTo(100);
        assertThat(event.getReservedSeats()).isEqualTo(1);
        verify(eventRepository, times(2)).save(any(Event.class));
    }

    @Test
    void shouldReuseExistingLocalEvent() {
        Event existing = new Event(EVENT_ID, "Rock Concert", LocalDateTime.now(), 100, 10);
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.of(existing));

        Reservation reservation = reservationService.eventReservation(EVENT_ID, user);

        assertThat(reservation.getEvent()).isSameAs(existing);
        assertThat(existing.getReservedSeats()).isEqualTo(11);
        verify(eventRepository, times(1)).save(existing);
    }

    @Test
    void shouldAllowReservingTheLastSeat() {
        Event existing = new Event(EVENT_ID, "Rock Concert", LocalDateTime.now(), 100, 99);
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.of(existing));

        reservationService.eventReservation(EVENT_ID, user);

        assertThat(existing.getReservedSeats()).isEqualTo(100);
    }

    @Test
    void shouldRejectReservationWhenEventIsFull() {
        Event full = new Event(EVENT_ID, "Rock Concert", LocalDateTime.now(), 100, 100);
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.of(full));

        assertThatThrownBy(() -> reservationService.eventReservation(EVENT_ID, user))
                .isInstanceOf(CustomException.class)
                .hasMessage("No available seats");

        assertThat(full.getReservedSeats()).isEqualTo(100);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldRejectReservationWhenEventIsOverbooked() {
        Event overbooked = new Event(EVENT_ID, "Rock Concert", LocalDateTime.now(), 100, 101);
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.of(overbooked));

        assertThatThrownBy(() -> reservationService.eventReservation(EVENT_ID, user))
                .isInstanceOf(CustomException.class);
    }

    @Test
    void shouldRejectReservationWhenEventHasZeroSeats() {
        Event noSeats = new Event(EVENT_ID, "Private show", LocalDateTime.now(), 0, 0);
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.of(noSeats));

        assertThatThrownBy(() -> reservationService.eventReservation(EVENT_ID, user))
                .isInstanceOf(CustomException.class)
                .hasMessage("No available seats");
    }

    @Test
    void shouldFillReservationFields() {
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.empty());

        reservationService.eventReservation(EVENT_ID, user);

        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository).save(captor.capture());
        Reservation saved = captor.getValue();
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getExternalEventId()).isEqualTo(EVENT_ID);
        assertThat(saved.getEventName()).isEqualTo("Rock Concert");
        assertThat(saved.getReservationDate()).isCloseTo(LocalDateTime.now(), within(5, ChronoUnit.SECONDS));
    }

    @Test
    void shouldStoreEventDateAtEightPm() {
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("2030-06-15"));
        when(eventRepository.findByExternalEventId(EVENT_ID)).thenReturn(Optional.empty());

        Reservation reservation = reservationService.eventReservation(EVENT_ID, user);

        assertThat(reservation.getEvent().getEventDate()).isEqualTo(LocalDateTime.of(2030, 6, 15, 20, 0));
    }

    @Test
    void shouldPropagateEventNotFoundFromClient() {
        when(ticketmasterClient.getEventById("missing")).thenThrow(new CustomException("Event not found"));

        assertThatThrownBy(() -> reservationService.eventReservation("missing", user))
                .isInstanceOf(CustomException.class);

        verifyNoInteractions(eventRepository, reservationRepository);
    }

    @Test
    void shouldFailOnInvalidEventDateFormat() {
        when(ticketmasterClient.getEventById(EVENT_ID)).thenReturn(tmEvent("15/06/2030"));

        assertThatThrownBy(() -> reservationService.eventReservation(EVENT_ID, user))
                .isInstanceOf(DateTimeParseException.class);

        verifyNoInteractions(reservationRepository);
    }

    @Test
    void shouldFail() {
        assertEquals(1,2);
    }

    private TicketmasterEvent tmEvent(String localDate) {
        StartResponse start = new StartResponse();
        start.setLocalDate(localDate);
        DateResponse dates = new DateResponse();
        dates.setStart(start);

        TicketmasterEvent event = new TicketmasterEvent();
        event.setId(EVENT_ID);
        event.setName("Rock Concert");
        event.setDates(dates);
        return event;
    }
}

