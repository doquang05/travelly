package com.travel.gateway.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final GatewayAuthenticationEntryPoint gatewayAuthenticationEntryPoint;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(corsSpec -> corsSpec.configurationSource(corsConfigurationSource()))
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(gatewayAuthenticationEntryPoint)
                )
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/api/v1/auth/login", "/api/v1/auth/register", "/api/v1/auth/google",
                                "/api/v1/auth/refresh-token", "/api/v1/auth/forgot-password/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/tours/**", "/api/v1/destinations",
                                "/api/v1/destinations/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/hotels/admin", "/api/v1/hotels/admin/**")
                        .authenticated()
                        .pathMatchers(HttpMethod.GET, "/api/v1/hotels", "/api/v1/hotels/*").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/bookings/location-share",
                                "/api/v1/bookings/location-share/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/payments/vnpay-callback").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/payments/vnpay-callback").permitAll()
                        .pathMatchers("/actuator/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(gatewayAuthenticationEntryPoint))
                .build();
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder(
            @Value("${security.jwt.signing-secret:}") String signingSecret,
            @Value("${security.jwt.issuer:travel-management}") String localIssuer,
            @Value("${security.jwt.audience:travel-api}") String localAudience,
            @Value("${keycloak.issuer-uri}") String keycloakIssuer,
            @Value("${keycloak.jwk-set-uri}") String keycloakJwkSetUri,
            @Value("${keycloak.client-id:travel-client}") String keycloakClientId) {
        if (signingSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SIGNING_SECRET must contain at least 32 bytes");
        }

        SecretKey key = new SecretKeySpec(signingSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        NimbusReactiveJwtDecoder localDecoder = NimbusReactiveJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        OAuth2TokenValidator<Jwt> localAudienceValidator = jwt ->
                jwt.getAudience().contains(localAudience)
                        && "access".equals(jwt.getClaimAsString("token_type"))
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                                new OAuth2Error("invalid_token", "Invalid access token claims", null));
        localDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(localIssuer),
                localAudienceValidator));

        NimbusReactiveJwtDecoder keycloakDecoder = NimbusReactiveJwtDecoder.withJwkSetUri(keycloakJwkSetUri)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        OAuth2TokenValidator<Jwt> keycloakAudienceValidator = jwt ->
                jwt.getAudience().contains(keycloakClientId)
                        || keycloakClientId.equals(jwt.getClaimAsString("azp"))
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                                new OAuth2Error("invalid_token", "Invalid Keycloak client", null));
        keycloakDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(keycloakIssuer),
                keycloakAudienceValidator));

        return token -> localDecoder.decode(token)
                .onErrorResume(localError -> keycloakDecoder.decode(token));
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}


