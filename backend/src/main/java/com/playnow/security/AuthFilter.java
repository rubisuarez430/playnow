package com.playnow.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.playnow.dto.ApiResponses.ErrorResponse;
import com.playnow.exception.UnauthorizedException;
import com.playnow.model.User;
import com.playnow.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Checks the session token (header "Authorization: Bearer ...") of every API request
 * and applies the access rules: 401 without a valid token, 403 without the needed role.
 * The authenticated user is stored in the request for the controllers.
 */
@Component
@Order(2)
public class AuthFilter extends OncePerRequestFilter {

    public static final String USER_ATTRIBUTE = "playnow.user";
    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public AuthFilter(JwtService jwtService, UserRepository userRepository, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        AccessRules.Level level = AccessRules.levelFor(request.getMethod(), path);
        String header = request.getHeader("Authorization");
        AuthenticatedUser user = null;

        if (header != null && header.startsWith(BEARER)) {
            try {
                user = jwtService.parse(header.substring(BEARER.length()).trim());
            } catch (UnauthorizedException e) {
                if (level != AccessRules.Level.PUBLIC) {
                    reject(response, HttpStatus.UNAUTHORIZED, e.getMessage());
                    return;
                }
            }
        }

        if (level != AccessRules.Level.PUBLIC) {
            if (user == null) {
                reject(response, HttpStatus.UNAUTHORIZED, "Debe iniciar sesión para realizar esta operación.");
                return;
            }
            // The account may have been blocked or deleted after the token was created
            if (!"GET".equalsIgnoreCase(request.getMethod()) || level == AccessRules.Level.ADMIN) {
                Optional<User> account = userRepository.findById(user.id());
                if (account.isEmpty()) {
                    reject(response, HttpStatus.UNAUTHORIZED, "La cuenta ya no existe.");
                    return;
                }
                if (account.get().isBlocked()) {
                    reject(response, HttpStatus.FORBIDDEN, "El usuario está bloqueado. Comuníquese con el administrador.");
                    return;
                }
                user = new AuthenticatedUser(user.id(), account.get().getRole(), user.name());
            }
            if (level == AccessRules.Level.ADMIN && !user.isAdmin()) {
                reject(response, HttpStatus.FORBIDDEN, "Esta operación es solo para administradores.");
                return;
            }
        }

        if (user != null) {
            request.setAttribute(USER_ATTRIBUTE, user);
        }
        chain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        if (status == HttpStatus.UNAUTHORIZED) {
            response.setHeader("WWW-Authenticate", "Bearer");
        }
        objectMapper.writeValue(response.getOutputStream(),
                new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message, null));
    }
}
