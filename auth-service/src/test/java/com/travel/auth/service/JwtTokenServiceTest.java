package com.travel.auth.service;

import com.travel.auth.constant.AccountStatus;
import com.travel.auth.constant.RoleCode;
import com.travel.auth.config.JwtTokenConfiguration;
import com.travel.auth.entity.RoleEntity;
import com.travel.auth.entity.UserEntity;
import com.travel.auth.repository.UserRepository;
import com.travel.auth.viewmodel.AuthTokenVm;
import com.travel.common.core.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtTokenServiceTest {

    @Test
    void issuesShortLivedAccessAndRefreshTokensAndRefreshesOnlyRefreshToken() {
        String secret = "a-local-jwt-signing-secret-that-is-long-enough";
        JwtTokenConfiguration configuration = new JwtTokenConfiguration();
        var key = configuration.jwtSigningKey(secret);
        JwtEncoder encoder = configuration.jwtEncoder(key);
        JwtDecoder decoder = configuration.jwtDecoder(key, "travel-management", "travel-api");
        UserRepository userRepository = mock(UserRepository.class);
        UUID userId = UUID.randomUUID();
        UserEntity user = UserEntity.builder()
                .id(userId)
                .email("traveler@example.com")
                .status(AccountStatus.ACTIVE)
                .roles(Set.of(RoleEntity.builder().code(RoleCode.ROLE_TOURIST).build()))
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        JwtTokenService service = new JwtTokenService(encoder, decoder, userRepository);
        ReflectionTestUtils.setField(service, "issuer", "travel-management");
        ReflectionTestUtils.setField(service, "audience", "travel-api");

        AuthTokenVm tokens = service.issueFor(user);
        assertEquals(userId.toString(), decoder.decode(tokens.getAccessToken()).getSubject());
        assertEquals("access", decoder.decode(tokens.getAccessToken()).getClaimAsString("token_type"));
        assertEquals("refresh", decoder.decode(tokens.getRefreshToken()).getClaimAsString("token_type"));
        assertThrows(BusinessException.class, () -> service.refresh(tokens.getAccessToken()));

        AuthTokenVm refreshed = service.refresh(tokens.getRefreshToken());
        assertEquals(userId.toString(), decoder.decode(refreshed.getAccessToken()).getSubject());
    }
}
