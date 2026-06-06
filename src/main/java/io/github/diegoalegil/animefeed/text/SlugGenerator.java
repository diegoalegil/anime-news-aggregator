package io.github.diegoalegil.animefeed.text;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Builds URL-friendly slugs from titles. Slugs are best effort and intentionally
 * non-unique: accents are transliterated, non-alphanumeric runs become single
 * hyphens, and the result is truncated. Titles without Latin characters (for
 * example Japanese-only titles) fall back to {@code "untitled"}.
 */
public final class SlugGenerator {

    private static final int MAX_LENGTH = 200;
    private static final String FALLBACK = "untitled";

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_SLUG_CHARS = Pattern.compile("[^a-z0-9]+");
    private static final Pattern EDGE_HYPHENS = Pattern.compile("(^-+)|(-+$)");

    private SlugGenerator() {
    }

    /**
     * Produces a lowercase, hyphen-separated slug from {@code input}.
     *
     * @param input the source text (may be {@code null})
     * @return a slug, or {@code "untitled"} if nothing usable remains
     */
    public static String slugify(String input) {
        if (input == null || input.isBlank()) {
            return FALLBACK;
        }
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFKD);
        String asciiLower = COMBINING_MARKS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
        String slug = trimHyphens(NON_SLUG_CHARS.matcher(asciiLower).replaceAll("-"));
        if (slug.length() > MAX_LENGTH) {
            slug = trimHyphens(slug.substring(0, MAX_LENGTH));
        }
        return slug.isEmpty() ? FALLBACK : slug;
    }

    private static String trimHyphens(String value) {
        return EDGE_HYPHENS.matcher(value).replaceAll("");
    }
}
