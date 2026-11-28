package com.travel.auth.service;

import com.travel.auth.constant.AccountStatus;
import com.travel.auth.entity.UserEntity;
import com.travel.auth.repository.UserRepository;
import com.travel.auth.viewmodel.AuthTokenVm;
import com.travel.common.core.exception.BusinessException;
import com.travel.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtTokenService {

    private static final Duration ACCESS_TOKEN_LIFETIME = Duration.ofMinutes(15);
    private static final Duration REFRESH_TOKEN_LIFETIME = Duration.ofDays(7);

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final UserRepository userRepository;

    @Value("${security.jwt.issuer}")
    private String issuer;

    @Value("${security.jwt.audience}")
    private String audience;

    public AuthTokenVm issueFor(UserEntity user) {
        List<String> roles = user.getRoles().stream()
                .map(role -> role.getCode().name())
                .sorted()
                .toList();
        Instant now = Instant.now();

        String accessToken = encode(user, roles, now, ACCESS_TOKEN_LIFETIME, "access");
        String refreshToken = encode(user, roles, now, REFRESH_TOKEN_LIFETIME, "refresh");
        return AuthTokenVm.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(ACCESS_TOKEN_LIFETIME.toSeconds())
                .build();
    }

    public AuthTokenVm refresh(String refreshToken) {
        Jwt claims = jwtDecoder.decode(refreshToken);
        if (!"refresh".equals(claims.getClaimAsString("token_type"))) {
            throw BusinessException.of(ErrorCode.AUTH_TOKEN_INVALID, "Refresh token không hợp lệ");
        }

        UUID userId;
        try {
            userId = UUID.fromString(claims.getSubject());
        } catch (IllegalArgumentException e) {
            throw BusinessException.of(ErrorCode.AUTH_TOKEN_INVALID, "Refresh token không hợp lệ");
        }

        UserEntity user = userRepository.findById(userId)
                .filter(account -> account.getStatus() == AccountStatus.ACTIVE)
                .orElseThrow(() -> BusinessException.of(
                        ErrorCode.AUTH_TOKEN_INVALID, "Tài khoản không còn hoạt động"));
        return issueFor(user);
    }

    private String encode(UserEntity user, List<String> roles, Instant now, Duration lifetime, String tokenType) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .claim("roles", roles)
                .claim("email", user.getEmail())
                .claim("token_type", tokenType)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims)).getTokenValue();
    }
}
