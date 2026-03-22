package com.ryanwoolf.authorizer.service;

import com.ryanwoolf.authorizer.util.Env;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Derives a stable lookup key for DynamoDB using HMAC-SHA256(apiKey, secret).
 * The secret must match the value used when provisioning partner rows.
 */
public final class HmacApiKeyLookupKeyService {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final int MIN_SECRET_UTF8_BYTES = 32;

    private final byte[] secretUtf8Bytes;

    public HmacApiKeyLookupKeyService() {
        this(Env.required("API_KEY_HMAC_SECRET"));
    }

    public HmacApiKeyLookupKeyService(String hmacSecretUtf8) {
        byte[] raw = hmacSecretUtf8.getBytes(StandardCharsets.UTF_8);
        if (raw.length < MIN_SECRET_UTF8_BYTES) {
            throw new IllegalStateException(
                    "API_KEY_HMAC_SECRET must be at least " + MIN_SECRET_UTF8_BYTES + " UTF-8 bytes");
        }
        this.secretUtf8Bytes = raw;
    }

    /**
     * Lowercase hex string stored in the DynamoDB partition key attribute ({@code apiKeyHash} by default).
     */
    public String lookupKeyHex(String apiKey) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secretUtf8Bytes, HMAC_SHA256));
            byte[] digest = mac.doFinal(apiKey.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Failed to compute API key lookup key", e);
        }
    }
}
