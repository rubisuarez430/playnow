package com.playnow.security;

import com.playnow.exception.ForbiddenException;
import com.playnow.exception.UnauthorizedException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.Optional;

/**
 * Gives the controllers the user authenticated by {@link AuthFilter} and checks ownership:
 * a client can only read or change their own data, an administrator can act on everything.
 */
@Component
public class CurrentUser {

    public Optional<AuthenticatedUser> find() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return Optional.empty();
        }
        return Optional.ofNullable((AuthenticatedUser) attributes.getAttribute(AuthFilter.USER_ATTRIBUTE,
                RequestAttributes.SCOPE_REQUEST));
    }

    public AuthenticatedUser require() {
        return find().orElseThrow(() -> new UnauthorizedException("Debe iniciar sesión para realizar esta operación."));
    }

    /** The user must be the owner of the data (same id) or an administrator. */
    public AuthenticatedUser requireSelfOrAdmin(Integer ownerId) {
        AuthenticatedUser user = require();
        if (!user.isAdmin() && !user.id().equals(ownerId)) {
            throw new ForbiddenException("No tiene permiso para acceder a los datos de otro usuario.");
        }
        return user;
    }
}
