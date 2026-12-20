package com.playnow.security;

import org.springframework.util.AntPathMatcher;

import java.util.List;

/**
 * Which API routes are public, which need a session and which are only for administrators.
 */
public final class AccessRules {

    /** Access level of a route. */
    public enum Level { PUBLIC, AUTHENTICATED, ADMIN }

    private record Rule(String method, String pattern) {
    }

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private static final List<Rule> PUBLIC = List.of(
            new Rule("POST", "/api/auth/login"),
            new Rule("POST", "/api/auth/register"),
            new Rule("GET", "/api/health"),
            new Rule("GET", "/api/stats"),
            new Rule("GET", "/api/products"),
            new Rule("GET", "/api/products/*"),
            new Rule("GET", "/api/products/*/image"),
            new Rule("GET", "/api/auctions"),
            new Rule("GET", "/api/auctions/stream"),
            new Rule("GET", "/api/auctions/*"),
            new Rule("GET", "/api/auctions/*/bids"),
            new Rule("GET", "/api/bids"));

    private static final List<Rule> ADMIN = List.of(
            new Rule("*", "/api/audit/**"),
            new Rule("*", "/api/audit"),
            new Rule("*", "/api/admin/**"),
            new Rule("GET", "/api/users"),
            new Rule("PATCH", "/api/users/*/block"),
            new Rule("POST", "/api/auctions/*/close"));

    private AccessRules() {
    }

    public static Level levelFor(String method, String path) {
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return Level.PUBLIC;
        }
        if (matches(ADMIN, method, path)) {
            return Level.ADMIN;
        }
        if (matches(PUBLIC, method, path)) {
            return Level.PUBLIC;
        }
        return Level.AUTHENTICATED;
    }

    private static boolean matches(List<Rule> rules, String method, String path) {
        return rules.stream().anyMatch(r -> ("*".equals(r.method()) || r.method().equalsIgnoreCase(method))
                && MATCHER.match(r.pattern(), path));
    }
}
