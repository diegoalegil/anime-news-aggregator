package io.github.diegoalegil.animenewsaggregator.feed;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Loads feed fixture files from {@code src/test/resources/feeds}.
 */
final class FeedFixtures {

    private FeedFixtures() {
    }

    static byte[] bytes(String fileName) {
        try {
            return new ClassPathResource("feeds/" + fileName).getContentAsByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Missing fixture: " + fileName, e);
        }
    }
}
