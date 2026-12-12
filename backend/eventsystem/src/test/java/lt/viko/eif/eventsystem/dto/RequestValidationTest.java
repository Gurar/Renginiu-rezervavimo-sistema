package lt.viko.eif.eventsystem.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private SignupRequest signup;

    @BeforeEach
    void setUp() {
        signup = new SignupRequest();
        signup.setUsername("admin");
        signup.setPassword("1234");
        signup.setFirstName("Jonas");
        signup.setLastName("Jonaitis");
        signup.setEmail("jonas@test.com");
    }

    @Test
    void validSignupShouldHaveNoViolations() {
        assertThat(validator.validate(signup)).isEmpty();
    }

    @Test
    void passwordShorterThanFourCharactersShouldBeRejected() {
        signup.setPassword("123");

        assertThat(messages(validator.validate(signup))).containsExactly("Password must be at least 4 characters");
    }

    @Test
    void passwordWithExactlyFourCharactersShouldBeAccepted() {
        signup.setPassword("abcd");

        assertThat(validator.validate(signup)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid-email", "jonas@", "@test.com", "jonas test@test.com"})
    void malformedEmailShouldBeRejected(String email) {
        signup.setEmail(email);

        assertThat(messages(validator.validate(signup))).containsExactly("Invalid email format");
    }

    @Test
    void blankUsernameShouldBeRejected() {
        signup.setUsername("   ");

        assertThat(messages(validator.validate(signup))).containsExactly("Username is required");
    }

    @Test
    void nullFieldsShouldAllBeReported() {
        assertThat(validator.validate(new SignupRequest())).hasSize(5);
    }

    @Test
    void signinWithBlankFieldsShouldBeRejected() {
        SigninRequest signin = new SigninRequest();
        signin.setUsername("");
        signin.setPassword("");

        assertThat(messages(validator.validate(signin)))
                .containsExactlyInAnyOrder("Username is required", "Password is required");
    }

    @Test
    void validSigninShouldHaveNoViolations() {
        SigninRequest signin = new SigninRequest();
        signin.setUsername("admin");
        signin.setPassword("1234");

        assertThat(validator.validate(signin)).isEmpty();
    }

    private <T> java.util.List<String> messages(Set<ConstraintViolation<T>> violations) {
        return violations.stream().map(ConstraintViolation::getMessage).toList();
    }
}

