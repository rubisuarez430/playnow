package com.playnow.controller;

import com.playnow.dto.ApiResponses.NotificationResponse;
import com.playnow.dto.ApiResponses.SuggestionResponse;
import com.playnow.dto.ApiResponses.UserResponse;
import com.playnow.dto.UpdateUserRequest;
import com.playnow.security.AuthenticatedUser;
import com.playnow.security.CurrentUser;
import com.playnow.service.NotificationService;
import com.playnow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * User, notification and suggestion endpoints.
 * A client can only use their own id; an administrator can use any id.
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    public UserController(UserService userService, NotificationService notificationService, CurrentUser currentUser) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.currentUser = currentUser;
    }

    /** GET /api/users - lists every user (administrator). */
    @GetMapping("/users")
    public List<UserResponse> list() {
        return userService.listAll().stream().map(UserResponse::from).toList();
    }

    /** GET /api/users/{id} - returns one user (the same user or an administrator). */
    @GetMapping("/users/{id}")
    public UserResponse get(@PathVariable Integer id) {
        currentUser.requireSelfOrAdmin(id);
        return UserResponse.from(userService.findById(id));
    }

    /** PUT /api/users/{id} - updates first and last name. */
    @PutMapping("/users/{id}")
    public UserResponse update(@PathVariable Integer id, @Valid @RequestBody UpdateUserRequest request) {
        AuthenticatedUser actor = currentUser.requireSelfOrAdmin(id);
        return UserResponse.from(userService.update(id, request, actor.id()));
    }

    /** PATCH /api/users/{id}/block - blocks or unblocks a client (administrator). */
    @PatchMapping("/users/{id}/block")
    public UserResponse toggleBlocked(@PathVariable Integer id) {
        return UserResponse.from(userService.toggleBlocked(id, currentUser.require().id()));
    }

    /** GET /api/users/{id}/notifications - notifications of the user, newest first. */
    @GetMapping("/users/{id}/notifications")
    public List<NotificationResponse> notifications(@PathVariable Integer id) {
        currentUser.requireSelfOrAdmin(id);
        return notificationService.listByUser(id).stream().map(NotificationResponse::from).toList();
    }

    /** PATCH /api/users/{id}/notifications/read - marks every notification as read. */
    @PatchMapping("/users/{id}/notifications/read")
    public Map<String, Integer> markAllAsRead(@PathVariable Integer id) {
        currentUser.requireSelfOrAdmin(id);
        return Map.of("updated", notificationService.markAllAsRead(id));
    }

    /** PATCH /api/notifications/{id}/read - marks one notification of the authenticated user as read. */
    @PatchMapping("/notifications/{id}/read")
    public NotificationResponse markAsRead(@PathVariable Integer id) {
        return NotificationResponse.from(notificationService.markAsRead(id, currentUser.require().id()));
    }

    /** GET /api/users/{id}/suggestions - products recommended for the user. */
    @GetMapping("/users/{id}/suggestions")
    public List<SuggestionResponse> suggestions(@PathVariable Integer id) {
        currentUser.requireSelfOrAdmin(id);
        return userService.listSuggestions(id).stream().map(SuggestionResponse::from).toList();
    }
}
