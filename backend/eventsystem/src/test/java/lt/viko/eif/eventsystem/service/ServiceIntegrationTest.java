package lt.viko.eif.eventsystem.service;

import lt.viko.eif.eventsystem.client.TicketmasterClient;
import lt.viko.eif.eventsystem.client.response.DateResponse;
import lt.viko.eif.eventsystem.client.response.StartResponse;
import lt.viko.eif.eventsystem.client.response.TicketmasterEvent;
import lt.viko.eif.eventsystem.db.EventRepository;
import lt.viko.eif.eventsystem.db.ReservationRepository;
import lt.viko.eif.eventsystem.db.UserCredentialRepository;
import lt.viko.eif.eventsystem.db.UserRepository;
import lt.viko.eif.eventsystem.dto.SigninRequest;
import lt.viko.eif.eventsystem.dto.SigninResponse;
import lt.viko.eif.eventsystem.dto.SignupRequest;
import lt.viko.eif.eventsystem.exception.CustomException;
import lt.viko.eif.eventsystem.model.Event;
import lt.viko.eif.eventsystem.model.User;
import lt.viko.eif.eventsystem.model.UserCredential;
import lt.viko.eif.eventsystem.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

// Integration tests: services + security + JPA + H2 working together (only the external API is mocked)
@SpringBootTest
class ServiceIntegrationIT {
    @Autowired private AuthenticationServices authenticationServices;
    @Autowired private ReservationService reservationService;
    @Autowired private UserRepository userRepository;
    @Autowired private UserCredentialRepository credentialRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    @MockitoBean private TicketmasterClient ticketmasterClient;

    @BeforeEach
    void cleanDatabase() {
        reservationRepository.deleteAll();
        eventRepository.deleteAll();
        credentialRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registeredUserShouldBeStoredWithHashedPassword() {
        authenticationServices.registerUser(signup("admin", "jonas@test.com"));

        UserCredential stored = credentialRepository.findByUsername("admin").orElseThrow();
        assertThat(stored.getPassword()).isNotEqualTo("1234");
        assertThat(passwordEncoder.matches("1234", stored.getPassword())).isTrue();
        assertThat(stored.getUser().getEmail()).isEqualTo("jonas@test.com");
    }

    @Test
    void registeredUserShouldSignInAndReceiveValidJwt() {
        authenticationServices.registerUser(signup("admin", "jonas@test.com"));

        SigninResponse response = authenticationServices.authenticateUser(signin("admin", "1234"));

        assertThat(jwtUtil.validateJwtToken(response.getToken())).isTrue();
        assertThat(jwtUtil.getUserFromToken(response.getToken())).isEqualTo("admin");
    }

    @Test
    void signInWithWrongPasswordShouldFail() {
        authenticationServices.registerUser(signup("admin", "jonas@test.com"));

        assertThatThrownBy(() -> authenticationServices.authenticateUser(signin("admin", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void duplicateRegistrationShouldNotCreateSecondUser() {
        authenticationServices.registerUser(signup("admin", "jonas@test.com"));

        assertThatThrownBy(() -> authenticationServices.registerUser(signup("admin", "other@test.com")))
                .isInstanceOf(CustomException.class);
        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void reservationsShouldPersistAndIncreaseReservedSeats() {
        User user = userRepository.save(new User("Jonas", "Jonaitis", "jonas@test.com"));
        when(ticketmasterClient.getEventById("evt-1")).thenReturn(tmEvent());

        reservationService.eventReservation("evt-1", user);
        reservationService.eventReservation("evt-1", user);

        Event event = eventRepository.findByExternalEventId("evt-1").orElseThrow();
        assertThat(event.getReservedSeats()).isEqualTo(2);
        assertThat(eventRepository.count()).isEqualTo(1);
        assertThat(reservationRepository.findByUser(user)).hasSize(2);
    }

    @Test
    void fullEventShouldNotPersistNewReservation() {
        User user = userRepository.save(new User("Jonas", "Jonaitis", "jonas@test.com"));
        eventRepository.save(new Event("evt-1", "Rock Concert", java.time.LocalDateTime.now(), 1, 1));
        when(ticketmasterClient.getEventById("evt-1")).thenReturn(tmEvent());

        assertThatThrownBy(() -> reservationService.eventReservation("evt-1", user))
                .isInstanceOf(CustomException.class);
        assertThat(reservationRepository.count()).isZero();
    }

    private SignupRequest signup(String username, String email) {
        SignupRequest r = new SignupRequest();
        r.setUsername(username);
        r.setPassword("1234");
        r.setFirstName("Jonas");
        r.setLastName("Jonaitis");
        r.setEmail(email);
        return r;
    }

    private SigninRequest signin(String username, String password) {
        SigninRequest r = new SigninRequest();
        r.setUsername(username);
        r.setPassword(password);
        return r;
    }

    private TicketmasterEvent tmEvent() {
        StartResponse start = new StartResponse();
        start.setLocalDate("2030-06-15");
        DateResponse dates = new DateResponse();
        dates.setStart(start);
        TicketmasterEvent e = new TicketmasterEvent();
        e.setId("evt-1");
        e.setName("Rock Concert");
        e.setDates(dates);
        return e;
    }
}

