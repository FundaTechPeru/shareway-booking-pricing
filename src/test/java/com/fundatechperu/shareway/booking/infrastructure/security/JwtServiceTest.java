package com.fundatechperu.shareway.booking.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fundatechperu.shareway.booking.support.TestTokens;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Unit tests of the bearer-token validation. No database or Spring context is needed.
 */
class JwtServiceTest {

    private final JwtService jwtService = new JwtService(new JwtProperties(TestTokens.SECRET));

    @Test
    void acceptsAValidToken() {
        UUID userId = UUID.randomUUID();

        Optional<AuthenticatedUser> user = jwtService.authenticate(TestTokens.passenger(userId));

        assertTrue(user.isPresent());
        assertEquals(userId, user.get().id());
        assertEquals(UserRole.PASSENGER, user.get().role());
    }

    @Test
    void rejectsATokenWithoutExpiration() {
        UUID userId = UUID.randomUUID();

        Optional<AuthenticatedUser> user =
                jwtService.authenticate(TestTokens.withoutExpiration(userId, "PASSENGER"));

        assertTrue(user.isEmpty());
    }

    @Test
    void rejectsAnExpiredToken() {
        Optional<AuthenticatedUser> user =
                jwtService.authenticate(TestTokens.expired(UUID.randomUUID(), "PASSENGER"));

        assertTrue(user.isEmpty());
    }

    @Test
    void rejectsATokenSignedWithAnotherSecret() {
        Optional<AuthenticatedUser> user =
                jwtService.authenticate(TestTokens.signedWithAnotherSecret(UUID.randomUUID(), "PASSENGER"));

        assertTrue(user.isEmpty());
    }
}
