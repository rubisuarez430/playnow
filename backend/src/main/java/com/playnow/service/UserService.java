package com.playnow.service;

import com.playnow.dto.RegisterRequest;
import com.playnow.dto.UpdateUserRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ConflictException;
import com.playnow.exception.InvalidCredentialsException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.exception.UserBlockedException;
import com.playnow.model.AiSuggestion;
import com.playnow.model.Role;
import com.playnow.model.User;
import com.playnow.repository.AiSuggestionRepository;
import com.playnow.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Locale;

/**
 * User business logic: registration, login, profile, blocking and suggestions.
 */
@Service
public class UserService {

    private static final int MINIMUM_AGE = 18;

    private final UserRepository userRepository;
    private final AiSuggestionRepository suggestionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditTrail auditTrail;

    public UserService(UserRepository userRepository, AiSuggestionRepository suggestionRepository,
                       PasswordEncoder passwordEncoder, AuditTrail auditTrail) {
        this.userRepository = userRepository;
        this.suggestionRepository = suggestionRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditTrail = auditTrail;
    }

    /** Registers a new client. The email must be unique and the user must be an adult. */
    @Transactional
    public User register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Ya existe un usuario registrado con el correo " + email + ".");
        }
        if (Period.between(request.birthDate(), LocalDate.now()).getYears() < MINIMUM_AGE) {
            throw new BusinessRuleException("birthDate", "Debe ser mayor de 18 años para registrarse.");
        }
        auditTrail.tag(null, AuditTrail.SOURCE_API);
        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setBirthDate(request.birthDate());
        user.setRole(Role.CLIENT);
        return userRepository.save(user);
    }

    /** Checks email and password and returns the user when they are correct. */
    @Transactional(readOnly = true)
    public User authenticate(String email, String password) {
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new InvalidCredentialsException("Correo o contraseña incorrectos."));
        if (user.isBlocked()) {
            throw new UserBlockedException("El usuario está bloqueado. Comuníquese con el administrador.");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public long count() {
        return userRepository.count();
    }

    @Transactional(readOnly = true)
    public List<User> listAll() {
        return userRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public User findById(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el usuario con id " + userId + "."));
    }

    /** Updates first and last name. */
    @Transactional
    public User update(Integer userId, UpdateUserRequest request, Integer actorId) {
        auditTrail.tag(actorId, AuditTrail.SOURCE_API);
        User user = findById(userId);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        return userRepository.save(user);
    }

    /** Blocks or unblocks a client. Administrators cannot be blocked. */
    @Transactional
    public User toggleBlocked(Integer userId, Integer actorId) {
        auditTrail.tag(actorId, AuditTrail.SOURCE_API);
        User user = findById(userId);
        if (user.isAdmin()) {
            throw new BusinessRuleException(null, "No se puede bloquear a un administrador.");
        }
        user.setBlocked(!user.isBlocked());
        return userRepository.save(user);
    }

    /** Products recommended for the user. */
    @Transactional(readOnly = true)
    public List<AiSuggestion> listSuggestions(Integer userId) {
        findById(userId);
        return suggestionRepository.findByUserId(userId);
    }
}
