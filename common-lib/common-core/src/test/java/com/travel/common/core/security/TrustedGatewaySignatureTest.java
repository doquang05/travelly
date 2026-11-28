package com.travel.common.core.security;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrustedGatewaySignatureTest {

    private static final String SECRET = "a-trusted-gateway-signing-secret-long-enough";

    @Test
    void verifiesSignatureForUnchangedIdentityAndRequest() {
        String timestamp = Long.toString(Instant.now().getEpochSecond());
        String signature = TrustedGatewaySignature.sign(
                SECRET, "user-1", "ROLE_TOURIST", "user@example.com", timestamp, "GET", "/api/v1/bookings");

        assertTrue(TrustedGatewaySignature.verify(
                SECRET, "user-1", "ROLE_TOURIST", "user@example.com", timestamp, "GET",
                "/api/v1/bookings", signature, Instant.now()));
    }

    @Test
    void rejectsTamperedIdentityOrRequest() {
        String timestamp = Long.toString(Instant.now().getEpochSecond());
        String signature = TrustedGatewaySignature.sign(
                SECRET, "user-1", "ROLE_TOURIST", "user@example.com", timestamp, "GET", "/api/v1/bookings");

        assertFalse(TrustedGatewaySignature.verify(
                SECRET, "user-2", "ROLE_TOURIST", "user@example.com", timestamp, "GET",
                "/api/v1/bookings", signature, Instant.now()));
        assertFalse(TrustedGatewaySignature.verify(
                SECRET, "user-1", "ROLE_TOURIST", "user@example.com", timestamp, "POST",
                "/api/v1/bookings", signature, Instant.now()));
    }

    @Test
    void rejectsExpiredSignaturesAndShortSecrets() {
        Instant signedAt = Instant.now().minusSeconds(31);
        String timestamp = Long.toString(signedAt.getEpochSecond());
        String signature = TrustedGatewaySignature.sign(
                SECRET, "user-1", "ROLE_TOURIST", "", timestamp, "GET", "/api/v1/bookings");

        assertFalse(TrustedGatewaySignature.verify(
                SECRET, "user-1", "ROLE_TOURIST", "", timestamp, "GET",
                "/api/v1/bookings", signature, Instant.now()));
        assertThrows(IllegalArgumentException.class,
                () -> TrustedGatewaySignature.validateSecret("short"));
    }
}
