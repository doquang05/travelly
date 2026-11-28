package com.travel.common.core.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

public final class TrustedGatewaySignature {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long MAX_AGE_SECONDS = 30;

    private TrustedGatewaySignature() {
    }

    public static void validateSecret(String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("TRUSTED_GATEWAY_SECRET must contain at least 32 bytes");
        }
    }

    public static String sign(
            String secret,
            String userId,
            String roles,
            String email,
            String timestamp,
            String method,
            String path) {
        validateSecret(secret);
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            mac.update(canonicalPayload(userId, roles, email, timestamp, method, path));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal());
        } catch (GeneralSecurityException | IOException e) {
            throw new IllegalStateException("Unable to sign trusted gateway identity", e);
        }
    }

    public static boolean verify(
            String secret,
            String userId,
            String roles,
            String email,
            String timestamp,
            String method,
            String path,
            String signature,
            Instant now) {
        if (signature == null || timestamp == null) {
            return false;
        }

        final Instant signedAt;
        try {
            signedAt = Instant.ofEpochSecond(Long.parseLong(timestamp));
        } catch (NumberFormatException | java.time.DateTimeException e) {
            return false;
        }
        if (Math.abs(ChronoUnit.SECONDS.between(signedAt, now)) > MAX_AGE_SECONDS) {
            return false;
        }

        byte[] expected = sign(secret, userId, roles, email, timestamp, method, path)
                .getBytes(StandardCharsets.US_ASCII);
        byte[] actual = signature.getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] canonicalPayload(
            String userId,
            String roles,
            String email,
            String timestamp,
            String method,
            String path) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            writeField(output, "travel-gateway-v1");
            writeField(output, userId);
            writeField(output, roles);
            writeField(output, email);
            writeField(output, timestamp);
            writeField(output, method);
            writeField(output, path);
        }
        return bytes.toByteArray();
    }

    private static void writeField(DataOutputStream output, String value) throws IOException {
        byte[] bytes = (value == null ? "" : value).getBytes(StandardCharsets.UTF_8);
        output.writeInt(bytes.length);
        output.write(bytes);
    }
}
