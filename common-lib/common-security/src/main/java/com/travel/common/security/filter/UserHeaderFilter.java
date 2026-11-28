package com.travel.common.security.filter;

import com.travel.common.security.context.UserContext;
import com.travel.common.core.security.TrustedGatewaySignature;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public class UserHeaderFilter extends OncePerRequestFilter {
    public static final String X_USER_ID = "X-User-Id";
    public static final String X_USER_ROLES = "X-User-Roles";
    public static final String X_USER_EMAIL = "X-User-Email";
    public static final String X_TRUSTED_TIMESTAMP = "X-Trusted-User-Timestamp";
    public static final String X_TRUSTED_SIGNATURE = "X-Trusted-User-Signature";

    private final String trustedGatewaySecret;

    public UserHeaderFilter(String trustedGatewaySecret) {
        TrustedGatewaySignature.validateSecret(trustedGatewaySecret);
        this.trustedGatewaySecret = trustedGatewaySecret;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String userId = request.getHeader(X_USER_ID);
            String userRoles = request.getHeader(X_USER_ROLES);
            String userEmail = request.getHeader(X_USER_EMAIL);
            String timestamp = request.getHeader(X_TRUSTED_TIMESTAMP);
            String signature = request.getHeader(X_TRUSTED_SIGNATURE);
            boolean hasIdentityHeaders = userId != null || userRoles != null || userEmail != null
                    || timestamp != null || signature != null;

            if (hasIdentityHeaders) {
                if (userId == null || userId.isBlank()
                        || userRoles == null || userRoles.isBlank()
                        || !TrustedGatewaySignature.verify(
                                trustedGatewaySecret,
                                userId,
                                userRoles,
                                userEmail,
                                timestamp,
                                request.getMethod(),
                                request.getRequestURI(),
                                signature,
                                Instant.now())) {
                    rejectUntrustedIdentity(response);
                    return;
                }

                UserContext.setUserId(userId);
                UserContext.setUserRoles(userRoles);
                List<GrantedAuthority> authorities = Arrays.stream(userRoles.split(","))
                        .map(String::trim)
                        .filter(role -> !role.isEmpty())
                        .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                        .map(SimpleGrantedAuthority::new)
                        .map(GrantedAuthority.class::cast)
                        .toList();

                if (userEmail != null && !userEmail.isBlank()) {
                    UserContext.setUserEmail(userEmail);
                }

                PreAuthenticatedAuthenticationToken authentication =
                        new PreAuthenticatedAuthenticationToken(userId, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
            SecurityContextHolder.clearContext();
        }
    }

    private void rejectUntrustedIdentity(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"success\":false,\"code\":\"AUTH-1001\",\"message\":\"Yêu cầu xác thực tài khoản\"}");
    }
}
