package io.github.diegoalegil.animefeed.text;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Normalizes free-text fields and derives the content hash used to detect
 * upstream edits. The content hash combines the normalized title and summary
 * with a NUL separator so that, for example, {@code ("a b","c")} and
 * {@code ("a","b c")} never collide.
 */
public final class TextNormalizer {

    private static final Pattern PUNCTUATION = Pattern.compile("[^\\p{L}\\p{N}\\s]+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");
    // NUL never occurs in normalized text, so spaces inside the title or summary
    // cannot shift the boundary and cause a hash collision.
    private static final char SEPARATOR = (char) 0;

    private TextNormalizer() {
    }

    /**
     * Normalizes a title for title-based matching: NFC-normalized, lowercased,
     * punctuation replaced by spaces and whitespace collapsed.
     *
     * @param title the title (may be {@code null})
     * @return the normalized title, or {@code ""} if the input is null/blank
     */
    public static String normalizeTitle(String title) {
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
     *
     * @param normalizedTitle the already-normalized title
     * @param summary         the raw summary (may be {@code null})
     * @return a SHA-256 hex content hash
     */
    public static String contentHash(String normalizedTitle, String summary) {
        String basis = safe(normalizedTitle) + SEPARATOR + normalizeText(summary);
        return HashGenerator.sha256Hex(basis);
    }

    private static String normalizeText(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return WHITESPACE.matcher(text.toLowerCase(Locale.ROOT)).replaceAll(" ").strip();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
