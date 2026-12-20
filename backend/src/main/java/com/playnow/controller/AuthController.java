package com.playnow.controller;

import com.playnow.dto.ApiResponses.LoginResponse;
import com.playnow.dto.ApiResponses.UserResponse;
import com.playnow.dto.LoginRequest;
import com.playnow.dto.RegisterRequest;
import com.playnow.exception.InvalidCredentialsException;
import com.playnow.model.User;
import com.playnow.security.CurrentUser;
import com.playnow.security.JwtService;
import com.playnow.security.LoginAttemptService;
import com.playnow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Registration, login and current user endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttempts;
    private final CurrentUser currentUser;

    public AuthController(UserService userService, JwtService jwtService, LoginAttemptService loginAttempts,
                          CurrentUser currentUser) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.loginAttempts = loginAttempts;
        this.currentUser = currentUser;
    }

    /** POST /api/auth/register - registers a new client and opens the session. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse register(@Valid @RequestBody RegisterRequest request) {
        return session(userService.register(request), "Registro exitoso");
    }

    /** POST /api/auth/login - checks email and password and returns the session token. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        loginAttempts.checkAllowed(request.email());
        try {
            User user = userService.authenticate(request.email(), request.password());
            loginAttempts.loginSucceeded(request.email());
            return session(user, "Autenticación satisfactoria");
        } catch (InvalidCredentialsException e) {
            loginAttempts.loginFailed(request.email());
            throw e;
        }
    }

    /** GET /api/auth/me - data of the user of the token. */
    @GetMapping("/me")
    public UserResponse me() {
        return UserResponse.from(userService.findById(currentUser.require().id()));
    }

    private LoginResponse session(User user, String message) {
        return new LoginResponse(true, message, jwtService.createToken(user), jwtService.nextExpiration(),
                UserResponse.from(user));
    }
}
