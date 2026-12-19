package com.playnow.controller;

import com.playnow.dto.ApiResponses.LoginResponse;
import com.playnow.dto.ApiResponses.UserResponse;
import com.playnow.dto.LoginRequest;
import com.playnow.dto.RegisterRequest;
import com.playnow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Registration and login endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** POST /api/auth/register - registers a new client. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return UserResponse.from(userService.register(request));
    }

    /** POST /api/auth/login - checks email and password. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return new LoginResponse(true, "Autenticación satisfactoria",
                UserResponse.from(userService.authenticate(request.email(), request.password())));
    }
}
