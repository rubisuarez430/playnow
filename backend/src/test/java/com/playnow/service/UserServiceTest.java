package com.playnow.service;

import com.playnow.dto.RegisterRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ConflictException;
import com.playnow.exception.InvalidCredentialsException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.exception.UserBlockedException;
import com.playnow.model.Role;
import com.playnow.model.User;
import com.playnow.repository.AiSuggestionRepository;
import com.playnow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests of the users module (registration, login and blocking).
 */
class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        service = new UserService(userRepository, mock(AiSuggestionRepository.class), passwordEncoder,
                mock(AuditTrail.class));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
    }

    private RegisterRequest request(String email, LocalDate birthDate) {
        return new RegisterRequest("Rubi", "Suarez", email, "Clave2026", birthDate);
    }

    @Test
    @DisplayName("Registering a new email stores the user with a hashed password")
    void registerNewEmail() {
        when(userRepository.existsByEmailIgnoreCase("nuevo@correo.com")).thenReturn(false);
        when(passwordEncoder.encode("Clave2026")).thenReturn("$2a$10$hashed");

        User created = service.register(request(" Nuevo@Correo.com ", LocalDate.of(2001, 5, 20)));

        assertEquals("nuevo@correo.com", created.getEmail());
        assertEquals("$2a$10$hashed", created.getPasswordHash());
        assertEquals(Role.CLIENT, created.getRole());
        verify(userRepository).save(created);
    }

    @Test
    @DisplayName("Registering a duplicated email throws a conflict (409)")
    void registerDuplicatedEmail() {
        when(userRepository.existsByEmailIgnoreCase("laura@correo.com")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.register(request("laura@correo.com", LocalDate.of(1998, 4, 12))));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Minors cannot register")
    void registerMinor() {
        when(userRepository.existsByEmailIgnoreCase(any())).thenReturn(false);

        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.register(request("menor@correo.com", LocalDate.now().minusYears(15))));
        assertEquals("birthDate", e.getField());
    }

    @Test
    @DisplayName("Valid credentials return the user")
    void authenticateValid() {
        User user = TestData.user(2, Role.CLIENT);
        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", user.getPasswordHash())).thenReturn(true);

        assertEquals(user, service.authenticate(user.getEmail(), "123456"));
    }

    @Test
    @DisplayName("A wrong password throws invalid credentials (401)")
    void authenticateWrongPassword() {
        User user = TestData.user(2, Role.CLIENT);
        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", user.getPasswordHash())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> service.authenticate(user.getEmail(), "wrong"));
    }

    @Test
    @DisplayName("A blocked user cannot log in (403)")
    void authenticateBlocked() {
        User user = TestData.user(5, Role.CLIENT);
        user.setBlocked(true);
        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", user.getPasswordHash())).thenReturn(true);

        assertThrows(UserBlockedException.class, () -> service.authenticate(user.getEmail(), "123456"));
    }

    @Test
    @DisplayName("Toggling the block of a client switches its state")
    void toggleBlockedClient() {
        User user = TestData.user(3, Role.CLIENT);
        when(userRepository.findById(3)).thenReturn(Optional.of(user));

        assertTrue(service.toggleBlocked(3, 1).isBlocked());
        assertFalse(service.toggleBlocked(3, 1).isBlocked());
    }

    @Test
    @DisplayName("Administrators cannot be blocked")
    void toggleBlockedAdmin() {
        when(userRepository.findById(1)).thenReturn(Optional.of(TestData.user(1, Role.ADMIN)));

        assertThrows(BusinessRuleException.class, () -> service.toggleBlocked(1, 1));
    }

    @Test
    @DisplayName("Looking up a missing user throws not found (404)")
    void findMissingUser() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99));
    }
}
