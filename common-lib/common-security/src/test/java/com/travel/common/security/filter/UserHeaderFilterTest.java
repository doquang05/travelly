package com.travel.common.security.filter;

import com.travel.common.core.security.TrustedGatewaySignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserHeaderFilterTest {

    private static final String SECRET = "a-trusted-gateway-signing-secret-long-enough";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rejectsCallerSuppliedIdentityHeadersWithoutGatewaySignature() throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader(UserHeaderFilter.X_USER_ID, "user-1");
        request.addHeader(UserHeaderFilter.X_USER_ROLES, "ROLE_ADMIN");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();

        new UserHeaderFilter(SECRET).doFilter(request, response, (req, res) -> chainCalled.set(true));

        assertEquals(401, response.getStatus());
        assertFalse(chainCalled.get());
    }

    @Test
    void acceptsIdentityOnlyWhenGatewaySignatureMatchesRequest() throws Exception {
        MockHttpServletRequest request = request();
        String timestamp = Long.toString(Instant.now().getEpochSecond());
        String roles = "ROLE_TOURIST";
        String signature = TrustedGatewaySignature.sign(
                SECRET, "user-1", roles, "", timestamp, request.getMethod(), request.getRequestURI());
        request.addHeader(UserHeaderFilter.X_USER_ID, "user-1");
        request.addHeader(UserHeaderFilter.X_USER_ROLES, roles);
        request.addHeader(UserHeaderFilter.X_TRUSTED_TIMESTAMP, timestamp);
        request.addHeader(UserHeaderFilter.X_TRUSTED_SIGNATURE, signature);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();

        new UserHeaderFilter(SECRET).doFilter(request, response, (req, res) -> {
            chainCalled.set(true);
            assertTrue(SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                    .stream().anyMatch(authority -> "ROLE_TOURIST".equals(authority.getAuthority())));
        });

        assertTrue(chainCalled.get());
        assertEquals(200, response.getStatus());
    }

    private MockHttpServletRequest request() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("GET");
        request.setRequestURI("/api/v1/bookings");
        return request;
    }
}
