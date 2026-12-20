package com.playnow.security;

import com.playnow.exception.TooManyRequestsException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Protection against brute-force attacks on the login: after 5 failed attempts
 * for the same email, new attempts are rejected for 15 minutes.
 */
@Service
public class LoginAttemptService {

    static final int MAX_ATTEMPTS = 5;
    static final Duration LOCK_TIME = Duration.ofMinutes(15);

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    /** Throws 429 when the email is temporarily locked. */
    public void checkAllowed(String email) {
        Attempts a = attempts.get(key(email));
        if (a != null && a.lockedUntil != null) {
            if (clock.instant().isBefore(a.lockedUntil)) {
                long minutes = Math.max(1, Duration.between(clock.instant(), a.lockedUntil).toMinutes() + 1);
                throw new TooManyRequestsException("Demasiados intentos fallidos. Intente de nuevo en "
                        + minutes + " minuto" + (minutes == 1 ? "" : "s") + ".");
            }
            attempts.remove(key(email));
        }
    }

    public void loginFailed(String email) {
        attempts.compute(key(email), (k, a) -> {
            Attempts current = a == null ? new Attempts() : a;
            current.failures++;
            if (current.failures >= MAX_ATTEMPTS) {
                current.lockedUntil = clock.instant().plus(LOCK_TIME);
            }
            return current;
        });
    }

    public void loginSucceeded(String email) {
        attempts.remove(key(email));
    }

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static final class Attempts {
        private int failures;
        private Instant lockedUntil;
    }
}
