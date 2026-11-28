package com.travel.gateway.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.mockito.Mockito;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityConfigTest {

    @Test
    void acceptsSignedAccessTokensButRejectsRefreshTokensAsCredentials() {
        String secret = "a-local-jwt-signing-secret-that-is-long-enough";
        SecretKey key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        ReactiveJwtDecoder decoder = new SecurityConfig(Mockito.mock(GatewayAuthenticationEntryPoint.class)).jwtDecoder(
                secret,
                "travel-management",
                "travel-api",
                "http://localhost:8080/realms/travel-realm",
                "http://localhost:8080/realms/travel-realm/protocol/openid-connect/certs",
                "travel-client");

        String access = issueToken(encoder, "access");
        String refresh = issueToken(encoder, "refresh");

        assertEquals("traveler-1", decoder.decode(access).block().getSubject());
        assertThrows(RuntimeException.class, () -> decoder.decode(refresh).block());
        assertThrows(RuntimeException.class, () -> decoder.decode("unsigned-token").block());
    }

    private String issueToken(JwtEncoder encoder, String tokenType) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("travel-management")
                .subject("traveler-1")
                .audience(List.of("travel-api"))
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(10)))
                .claim("roles", List.of("ROLE_TOURIST"))
                .claim("token_type", tokenType)
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
