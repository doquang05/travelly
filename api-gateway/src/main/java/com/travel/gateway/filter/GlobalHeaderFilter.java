package com.travel.gateway.filter;

import com.travel.common.core.security.TrustedGatewaySignature;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Principal;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Component
public class GlobalHeaderFilter implements GlobalFilter, Ordered {

    private static final String X_USER_ID = "X-User-Id";
    private static final String X_USER_ROLES = "X-User-Roles";
    private static final String X_USER_EMAIL = "X-User-Email";
    private static final String X_TRUSTED_TIMESTAMP = "X-Trusted-User-Timestamp";
    private static final String X_TRUSTED_SIGNATURE = "X-Trusted-User-Signature";
    private static final Principal NO_PRINCIPAL = () -> "anonymous";

    private final String trustedGatewaySecret;

    public GlobalHeaderFilter(@Value("${security.gateway-header-secret:}") String trustedGatewaySecret) {
        TrustedGatewaySignature.validateSecret(trustedGatewaySecret);
        this.trustedGatewaySecret = trustedGatewaySecret;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpRequest sanitizedRequest = request.mutate()
                .headers(headers -> {
                    headers.remove(X_USER_ID);
                    headers.remove(X_USER_ROLES);
                    headers.remove(X_USER_EMAIL);
                    headers.remove(X_TRUSTED_TIMESTAMP);
                    headers.remove(X_TRUSTED_SIGNATURE);
                })
                .build();
        ServerWebExchange sanitizedExchange = exchange.mutate().request(sanitizedRequest).build();

        return exchange.getPrincipal()
                .defaultIfEmpty(NO_PRINCIPAL)
                .flatMap(principal -> {
                    if (!(principal instanceof JwtAuthenticationToken authentication)) {
                        return chain.filter(sanitizedExchange);
                    }
                    return forwardAuthenticatedRequest(
                            sanitizedExchange, chain, authentication.getToken());
                });
    }

    private Mono<Void> forwardAuthenticatedRequest(
            ServerWebExchange exchange,
            GatewayFilterChain chain,
            Jwt jwt) {
        String userId = jwt.getSubject();
        if (userId == null || userId.isBlank()) {
            return chain.filter(exchange);
        }

        String roles = getRoles(jwt);
        String email = jwt.getClaimAsString("email");
        String timestamp = Long.toString(Instant.now().getEpochSecond());
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getRawPath();
        String signature = TrustedGatewaySignature.sign(
                trustedGatewaySecret, userId, roles, email, timestamp, method, path);

        ServerHttpRequest authenticatedRequest = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.set(X_USER_ID, userId);
                    headers.set(X_USER_ROLES, roles);
                    if (email != null && !email.isBlank()) {
                        headers.set(X_USER_EMAIL, email);
                    }
                    headers.set(X_TRUSTED_TIMESTAMP, timestamp);
                    headers.set(X_TRUSTED_SIGNATURE, signature);
                })
                .build();
        return chain.filter(exchange.mutate().request(authenticatedRequest).build());
    }

    private String getRoles(Jwt jwt) {
        TreeSet<String> roles = new TreeSet<>();
        addRoles(roles, jwt.getClaims().get("roles"));

        Object realmAccess = jwt.getClaims().get("realm_access");
        if (realmAccess instanceof Map<?, ?> realmAccessMap) {
            addRoles(roles, realmAccessMap.get("roles"));
        }
        return roles.stream().collect(Collectors.joining(","));
    }

    private void addRoles(TreeSet<String> roles, Object claim) {
        if (claim instanceof Collection<?> values) {
            for (Object value : values) {
                if (value instanceof String role && !role.isBlank()) {
                    String normalized = role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
                    roles.add(normalized);
                }
            }
        } else if (claim instanceof String value && !value.isBlank()) {
            for (String role : value.split(",")) {
                String normalizedRole = role.trim();
                if (!normalizedRole.isEmpty()) {
                    roles.add(normalizedRole.startsWith("ROLE_")
                            ? normalizedRole
                            : "ROLE_" + normalizedRole.toUpperCase());
                }
            }
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
