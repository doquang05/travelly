package com.travel.auth.service;

import com.travel.common.core.exception.BusinessException;
import com.travel.common.core.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GoogleIdTokenVerifier {

    private static final List<String> GOOGLE_ISSUERS = List.of(
            "https://accounts.google.com",
            "accounts.google.com");

    private final JwtDecoder decoder;
    private final String clientId;

    public GoogleIdTokenVerifier(@Value("${google.client-id:}") String clientId) {
        this.clientId = clientId;
        NimbusJwtDecoder googleDecoder = NimbusJwtDecoder
                .withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        OAuth2TokenValidator<Jwt> issuerValidator = jwt ->
                jwt.getIssuer() != null && GOOGLE_ISSUERS.contains(jwt.getIssuer().toString())
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                                new OAuth2Error("invalid_token", "Invalid Google token issuer", null));
        OAuth2TokenValidator<Jwt> audienceValidator = jwt ->
                jwt.getAudience().contains(clientId)
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                                new OAuth2Error("invalid_token", "Invalid Google token audience", null));
        googleDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefault(),
                issuerValidator,
                audienceValidator));
        this.decoder = googleDecoder;
    }

    public GoogleIdentity verify(String idToken) {
        if (clientId == null || clientId.isBlank()) {
            throw BusinessException.of(
                    ErrorCode.BAD_REQUEST, "Đăng nhập Google chưa được cấu hình trên máy chủ");
        }
        try {
            Jwt jwt = decoder.decode(idToken);
            Boolean emailVerified = jwt.getClaim("email_verified");
            String email = jwt.getClaimAsString("email");
            if (!Boolean.TRUE.equals(emailVerified) || email == null || email.isBlank()) {
                throw BusinessException.of(ErrorCode.AUTH_TOKEN_INVALID, "Tài khoản Google chưa xác minh email");
            }
            return new GoogleIdentity(
                    email.trim().toLowerCase(),
                    jwt.getClaimAsString("name"),
                    jwt.getClaimAsString("picture"));
        } catch (BusinessException e) {
            throw e;
        } catch (JwtException e) {
            throw BusinessException.of(ErrorCode.AUTH_TOKEN_INVALID, "Google ID token không hợp lệ hoặc đã hết hạn");
        }
    }

    public record GoogleIdentity(String email, String fullName, String avatarUrl) {
    }
}
