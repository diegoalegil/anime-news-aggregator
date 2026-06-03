package io.github.diegoalegil.animenewsaggregator.support;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Produces stable SHA-256 hex digests. Used for deduplication and content
 * hashes, which must be reproducible across runs and JVMs (so
 * {@link String#hashCode()} is deliberately not used).
 */
@Component
public class HashGenerator {

    private static final HexFormat HEX = HexFormat.of();

    public String sha256Hex(String value) {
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
