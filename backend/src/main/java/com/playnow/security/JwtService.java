package com.playnow.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.playnow.exception.UnauthorizedException;
import com.playnow.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Creates and checks JSON Web Tokens (JWT) signed with HMAC-SHA256 (algorithm HS256, RFC 7519).
 * <p>
 * The token carries the user id (sub), the role, the name and the expiration date (exp).
 * The signature proves that the server created it: if anybody changes a single character
 * (for example the role), the signature no longer matches and the token is rejected.
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private static final String HEADER = ENCODER.encodeToString(
            "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    private static final int MIN_SECRET_BYTES = 32;

    private final byte[] secret;
    private final Duration expiration;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Clock clock;

    @Autowired
    public JwtService(@Value("${playnow.jwt.secret:}") String secret,
                      @Value("${playnow.jwt.expiration-minutes:120}") long expirationMinutes) {
        this(secret, Duration.ofMinutes(expirationMinutes), Clock.systemUTC());
    }

    JwtService(String secret, Duration expiration, Clock clock) {
        this.expiration = expiration;
        this.clock = clock;
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            byte[] random = new byte[MIN_SECRET_BYTES];
            new SecureRandom().nextBytes(random);
            this.secret = random;
            log.warn("JWT_SECRET no está configurado (mínimo 32 caracteres): se usa una clave temporal. "
                    + "Las sesiones se cerrarán al reiniciar el servidor.");
        } else {
            this.secret = secret.getBytes(StandardCharsets.UTF_8);
        }
    }

    /** Session token for the user. */
    public String createToken(User user) {
        Instant now = clock.instant();
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", String.valueOf(user.getId()));
        claims.put("role", user.getRole());
        claims.put("name", user.getFirstName());
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", now.plus(expiration).getEpochSecond());
        try {
            String payload = ENCODER.encodeToString(mapper.writeValueAsBytes(claims));
            String content = HEADER + "." + payload;
            return content + "." + ENCODER.encodeToString(sign(content));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo crear el token.", e);
        }
    }

    /** Expiration date of a new token created now. */
    public Instant nextExpiration() {
        return clock.instant().plus(expiration);
    }

    /** Checks the signature and the expiration date and returns the user of the token. */
    public AuthenticatedUser parse(String token) {
        String[] parts = token == null ? new String[0] : token.split("\\.");
        if (parts.length != 3 || !HEADER.equals(parts[0])) {
            throw new UnauthorizedException("El token de sesión no es válido.");
        }
        byte[] expected = sign(parts[0] + "." + parts[1]);
        byte[] received;
        try {
            received = DECODER.decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("El token de sesión no es válido.");
        }
        // Constant-time comparison, so the signature cannot be guessed by measuring times
        if (!MessageDigest.isEqual(expected, received)) {
            throw new UnauthorizedException("El token de sesión no es válido.");
        }
        Map<String, Object> claims;
        try {
            claims = mapper.readValue(DECODER.decode(parts[1]), new TypeReference<>() { });
        } catch (Exception e) {
            throw new UnauthorizedException("El token de sesión no es válido.");
        }
        long exp = ((Number) claims.getOrDefault("exp", 0)).longValue();
        if (clock.instant().getEpochSecond() >= exp) {
            throw new UnauthorizedException("La sesión expiró. Inicie sesión de nuevo.");
        }
        return new AuthenticatedUser(Integer.valueOf((String) claims.get("sub")),
                (String) claims.get("role"), (String) claims.get("name"));
    }

    private byte[] sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 no está disponible.", e);
        }
    }
}
