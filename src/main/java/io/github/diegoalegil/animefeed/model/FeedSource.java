package io.github.diegoalegil.animefeed.model;

/**
 * A configured feed to fetch. The format (RSS 2.0 or Atom) is detected at parse
 * time, so only a display name and a URL are required.
 *
 * @param name a human-readable source name (for example {@code "Anime News Network"});
 *             carried through to {@link NormalizedItem#sourceName()}
 * @param url  the feed URL to fetch; must be absolute (http or https)
 */
public record FeedSource(String name, String url) {

    /**
     * Validates that both fields carry text.
     *
     * @throws IllegalArgumentException if {@code name} or {@code url} is null or blank
     */
    public FeedSource {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Feed source name must not be blank");
        }
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Feed source url must not be blank");
        }
    }
}
