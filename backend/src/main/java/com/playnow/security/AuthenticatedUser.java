package com.playnow.security;

import com.playnow.model.Role;

/**
 * User identified by the session token of the current request.
 */
public record AuthenticatedUser(Integer id, String role, String name) {

    public boolean isAdmin() {
        return Role.ADMIN.equals(role);
    }
}
