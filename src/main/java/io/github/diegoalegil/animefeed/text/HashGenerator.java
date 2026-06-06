package io.github.diegoalegil.animefeed.text;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Produces stable SHA-256 hex digests. Used for deduplication and content
 * hashes, which must be reproducible across runs and JVMs (so
 * {@link String#hashCode()} is deliberately not used).
 */
public final class HashGenerator {

    private static final HexFormat HEX = HexFormat.of();

    private HashGenerator() {
    }

    /**
     * Returns the SHA-256 digest of the UTF-8 bytes of {@code value}, as
     * lowercase hex. A {@code null} value is treated as the empty string.
     *
     * @param value the input (may be {@code null})
     * @return a 64-character lowercase hex digest
     */
    public static String sha256Hex(String value) {
        byte[] bytes = (value == null ? "" : value).getBytes(StandardCharsets.UTF_8);
        return HEX.formatHex(newDigest().digest(bytes));
    }

    private static MessageDigest newDigest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required but not available", e);
        }
    }
}
