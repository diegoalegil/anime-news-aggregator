package io.github.diegoalegil.animefeed;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Loads feed fixture files from {@code src/test/resources/feeds} via the
 * classpath (no Spring, no filesystem assumptions).
 */
public final class FeedFixtures {

    private FeedFixtures() {
    }

    public static byte[] bytes(String fileName) {
        try (InputStream in = FeedFixtures.class.getResourceAsStream("/feeds/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Missing fixture: " + fileName);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed reading fixture: " + fileName, e);
        }
    }
}
