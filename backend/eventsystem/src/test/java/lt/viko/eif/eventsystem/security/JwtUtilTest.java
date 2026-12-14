package lt.viko.eif.eventsystem.security;

import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {
    private static final String SECRET = "mysecretmysecretmysecretmysecret";
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET, 36000);
    }

    @Test
    void shouldGenerateToken() {
        String token = jwtUtil.generateToken("admin");

        assertNotNull(token);
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void shouldReturnUsernameFromToken() {
        String token = jwtUtil.generateToken("admin");
        String username = jwtUtil.getUserFromToken(token);
        assertEquals("admin", username);
    }

    @Test
    void shouldReturnTrueValidadJwtToken() {
        String token = jwtUtil.generateToken("admin");
        boolean isValid = jwtUtil.validateJwtToken(token);

        assertTrue(isValid);
    }

    @Test
    void shouldReturnFalseForInvalidToken() {
        boolean isValid = jwtUtil.validateJwtToken("invalid token");

        assertFalse(isValid);
    }

    @Test
    void shouldReturnFalseForEmptyToken() {
        assertFalse(jwtUtil.validateJwtToken(""));
    }

    @Test
    void shouldReturnFalseForExpiredToken() {
        JwtUtil expiredUtil = new JwtUtil(SECRET, -1000);
        String token = expiredUtil.generateToken("admin");

        assertFalse(jwtUtil.validateJwtToken(token));
    }

    @Test
    void shouldReturnFalseForTokenSignedWithOtherKey() {
        JwtUtil otherUtil = new JwtUtil("anothersecretanothersecretanother", 36000);
        String foreignToken = otherUtil.generateToken("admin");

        assertFalse(jwtUtil.validateJwtToken(foreignToken));
    }

    @Test
    void shouldReturnFalseForTamperedToken() {
        String token = jwtUtil.generateToken("admin");
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");

        assertFalse(jwtUtil.validateJwtToken(tampered));
    }

    @Test
    void shouldThrowWhenReadingUserFromInvalidToken() {
        assertThatThrownBy(() -> jwtUtil.getUserFromToken("invalid.token.value"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void shouldRejectTooShortSecret() {
        assertThatThrownBy(() -> new JwtUtil("short-secret", 36000))
                .isInstanceOf(WeakKeyException.class);
    }
}

