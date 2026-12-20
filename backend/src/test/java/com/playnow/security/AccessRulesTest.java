package com.playnow.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.playnow.security.AccessRules.Level.ADMIN;
import static com.playnow.security.AccessRules.Level.AUTHENTICATED;
import static com.playnow.security.AccessRules.Level.PUBLIC;
import static com.playnow.security.AccessRules.levelFor;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of the access level of each API route.
 */
class AccessRulesTest {

    @Test
    @DisplayName("Reading auctions and products, logging in and the health check are public")
    void publicRoutes() {
        assertEquals(PUBLIC, levelFor("POST", "/api/auth/login"));
        assertEquals(PUBLIC, levelFor("GET", "/api/auctions"));
        assertEquals(PUBLIC, levelFor("GET", "/api/auctions/5/bids"));
        assertEquals(PUBLIC, levelFor("GET", "/api/auctions/stream"));
        assertEquals(PUBLIC, levelFor("GET", "/api/products/3/image"));
        assertEquals(PUBLIC, levelFor("GET", "/api/health"));
        assertEquals(PUBLIC, levelFor("OPTIONS", "/api/users"));
    }

    @Test
    @DisplayName("Writing data and personal data need a session")
    void authenticatedRoutes() {
        assertEquals(AUTHENTICATED, levelFor("POST", "/api/auctions/5/bids"));
        assertEquals(AUTHENTICATED, levelFor("POST", "/api/products"));
        assertEquals(AUTHENTICATED, levelFor("DELETE", "/api/products/3"));
        assertEquals(AUTHENTICATED, levelFor("GET", "/api/users/2/notifications"));
        assertEquals(AUTHENTICATED, levelFor("GET", "/api/auth/me"));
    }

    @Test
    @DisplayName("Audit, reports, user list, blocking and closing auctions are for administrators")
    void adminRoutes() {
        assertEquals(ADMIN, levelFor("GET", "/api/audit"));
        assertEquals(ADMIN, levelFor("GET", "/api/admin/auction-summary"));
        assertEquals(ADMIN, levelFor("GET", "/api/users"));
        assertEquals(ADMIN, levelFor("PATCH", "/api/users/3/block"));
        assertEquals(ADMIN, levelFor("POST", "/api/auctions/5/close"));
    }
}
