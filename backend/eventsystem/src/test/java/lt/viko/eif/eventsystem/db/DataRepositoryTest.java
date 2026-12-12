package lt.viko.eif.eventsystem.db;

import lt.viko.eif.eventsystem.model.Event;
import lt.viko.eif.eventsystem.model.Reservation;
import lt.viko.eif.eventsystem.model.User;
import lt.viko.eif.eventsystem.model.UserCredential;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Integration tests: Spring Data repositories against a real (in-memory H2) database
@DataJpaTest
class DataRepositoryTest {
    @Autowired private UserRepository userRepository;
    @Autowired private UserCredentialRepository credentialRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private ReservationRepository reservationRepository;

    @Test
    void shouldFindUserByEmail() {
        userRepository.save(new User("Jonas", "Jonaitis", "jonas@test.com"));

        assertThat(userRepository.findByEmail("jonas@test.com")).isPresent();
        assertThat(userRepository.existsByEmail("jonas@test.com")).isTrue();
        assertThat(userRepository.existsByEmail("nobody@test.com")).isFalse();
    }

    @Test
    void shouldRejectDuplicateEmail() {
        userRepository.saveAndFlush(new User("Jonas", "Jonaitis", "dup@test.com"));

        assertThatThrownBy(() -> userRepository.saveAndFlush(new User("Petras", "Petraitis", "dup@test.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldFindCredentialByUsernameWithLinkedUser() {
        User user = userRepository.save(new User("Jonas", "Jonaitis", "jonas@test.com"));
        credentialRepository.save(new UserCredential(user, "admin", "hash"));

        Optional<UserCredential> found = credentialRepository.findByUsername("admin");

        assertThat(found).isPresent();
        assertThat(found.get().getUser().getEmail()).isEqualTo("jonas@test.com");
        assertThat(credentialRepository.existsByUsername("admin")).isTrue();
        assertThat(credentialRepository.existsByUsername("ADMIN2")).isFalse();
    }

    @Test
    void shouldRejectDuplicateUsername() {
        User first = userRepository.save(new User("A", "A", "a@test.com"));
        User second = userRepository.save(new User("B", "B", "b@test.com"));
        credentialRepository.saveAndFlush(new UserCredential(first, "admin", "hash"));

        assertThatThrownBy(() -> credentialRepository.saveAndFlush(new UserCredential(second, "admin", "hash")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldFindEventByExternalId() {
        eventRepository.save(new Event("ext-1", "Concert", LocalDateTime.of(2030, 1, 1, 20, 0), 100, 0));

        assertThat(eventRepository.findByExternalEventId("ext-1"))
                .get().extracting(Event::getTitle).isEqualTo("Concert");
        assertThat(eventRepository.findByExternalEventId("unknown")).isEmpty();
    }

    @Test
    void shouldFindReservationsOnlyForGivenUser() {
        User jonas = userRepository.save(new User("Jonas", "Jonaitis", "jonas@test.com"));
        User petras = userRepository.save(new User("Petras", "Petraitis", "petras@test.com"));
        Event event = eventRepository.save(new Event("ext-1", "Concert", LocalDateTime.now(), 100, 0));
        reservationRepository.save(reservation(jonas, event));
        reservationRepository.save(reservation(jonas, event));
        reservationRepository.save(reservation(petras, event));

        List<Reservation> jonasReservations = reservationRepository.findByUser(jonas);

        assertThat(jonasReservations).hasSize(2)
                .allSatisfy(r -> assertThat(r.getUser().getId()).isEqualTo(jonas.getId()));
    }

    private Reservation reservation(User user, Event event) {
        Reservation r = new Reservation();
        r.setUser(user);
        r.setEvent(event);
        r.setExternalEventId(event.getExternalEventId());
        r.setEventName(event.getTitle());
        r.setReservationDate(LocalDateTime.now());
        return r;
    }
}


