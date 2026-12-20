package com.playnow.security;

import com.playnow.exception.UnauthorizedException;
import com.playnow.model.Role;
import com.playnow.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the session tokens (JWT HS256).
 */
class JwtServiceTest {

    private static final String SECRET = "test-secret-with-more-than-thirty-two-characters";

    private MutableClock clock;
    private JwtService service;
    private User user;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        clock = new MutableClock();
        service = new JwtService(SECRET, Duration.ofMinutes(120), clock);
        user = new User();
        user.setFirstName("Andrés");
        user.setRole(Role.CLIENT);
        Field id = User.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(user, 2);
    }

    @Test
    @DisplayName("A token created by the server is accepted and carries the user and role")
    void roundTrip() {
        AuthenticatedUser parsed = service.parse(service.createToken(user));

        assertEquals(2, parsed.id());
        assertEquals(Role.CLIENT, parsed.role());
        assertEquals("Andrés", parsed.name());
    }

    @Test
    @DisplayName("A token whose content was changed (e.g. role admin) is rejected")
    void tamperedPayload() {
        String[] parts = service.createToken(user).split("\\.");
        String forged = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"2\",\"role\":\"admin\",\"name\":\"X\",\"exp\":9999999999}".getBytes(StandardCharsets.UTF_8));

        assertThrows(UnauthorizedException.class, () -> service.parse(parts[0] + "." + forged + "." + parts[2]));
    }

    @Test
    @DisplayName("A token signed with another secret is rejected")
    void otherSecret() {
        String token = new JwtService("another-secret-with-more-than-thirty-two-chars", Duration.ofMinutes(5), clock)
                .createToken(user);

        assertThrows(UnauthorizedException.class, () -> service.parse(token));
    }

    @Test
    @DisplayName("An expired token is rejected with a clear message")
    void expired() {
        String token = service.createToken(user);
        clock.advance(Duration.ofMinutes(121));

        UnauthorizedException e = assertThrows(UnauthorizedException.class, () -> service.parse(token));
        assertTrue(e.getMessage().contains("expiró"));
    }

    @Test
    @DisplayName("Malformed tokens are rejected")
    void malformed() {
        assertThrows(UnauthorizedException.class, () -> service.parse(null));
        assertThrows(UnauthorizedException.class, () -> service.parse("abc"));
        assertThrows(UnauthorizedException.class, () -> service.parse("a.b.c"));
    }
}
