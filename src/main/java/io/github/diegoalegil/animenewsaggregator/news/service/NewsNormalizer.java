package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.support.HashGenerator;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Normalizes free-text fields and derives the content hash used to detect
 * upstream edits. The content hash combines the normalized title and summary
 * with a NUL separator so that, for example, ("a b","c") and ("a","b c") never
 * collide.
 */
@Component
public class NewsNormalizer {

    private static final Pattern PUNCTUATION = Pattern.compile("[^\\p{L}\\p{N}\\s]+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");
    // NUL never occurs in normalized text, so spaces inside the title or summary
    // cannot shift the boundary and cause a hash collision.
    private static final char SEPARATOR = (char) 0;

    private final HashGenerator hashGenerator;

    public NewsNormalizer(HashGenerator hashGenerator) {
        this.hashGenerator = hashGenerator;
    }

    /**
     * Normalizes a title for title-based matching: NFC-normalized, lowercased,
     * punctuation replaced by spaces and whitespace collapsed.
     */
    public String normalizeTitle(String title) {
        if (title == null || title.isBlank()) {
            return "";
        }
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
        normalized = PUNCTUATION.matcher(normalized).replaceAll(" ");
        return WHITESPACE.matcher(normalized).replaceAll(" ").strip();
    }

    /**
     * Builds a stable content hash from the normalized title and summary. A
     * change in either value changes the hash, signalling that a stored item
     * should be refreshed.
     */
    public String contentHash(String normalizedTitle, String summary) {
        String basis = safe(normalizedTitle) + SEPARATOR + normalizeText(summary);
        return hashGenerator.sha256Hex(basis);
    }

    private String normalizeText(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return WHITESPACE.matcher(text.toLowerCase(Locale.ROOT)).replaceAll(" ").strip();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
