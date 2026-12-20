package com.playnow.security;

import com.playnow.exception.TooManyRequestsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the login brute-force protection.
 */
class LoginAttemptServiceTest {

    private MutableClock clock;
    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        service = new LoginAttemptService(clock);
    }

    @Test
    @DisplayName("After 5 failed attempts the email is locked (429)")
    void locksAfterFiveFailures() {
        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS; i++) {
            assertDoesNotThrow(() -> service.checkAllowed("user@correo.com"));
            service.loginFailed("USER@correo.com");
        }
        assertThrows(TooManyRequestsException.class, () -> service.checkAllowed("user@correo.com"));
    }

    @Test
    @DisplayName("The lock ends after 15 minutes")
    void unlocksAfterLockTime() {
        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS; i++) {
            service.loginFailed("user@correo.com");
        }
        clock.advance(LoginAttemptService.LOCK_TIME.plus(Duration.ofSeconds(1)));

        assertDoesNotThrow(() -> service.checkAllowed("user@correo.com"));
    }

    @Test
    @DisplayName("A successful login resets the counter")
    void successResets() {
        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS - 1; i++) {
            service.loginFailed("user@correo.com");
        }
        service.loginSucceeded("user@correo.com");
        service.loginFailed("user@correo.com");

        assertDoesNotThrow(() -> service.checkAllowed("user@correo.com"));
    }
}
