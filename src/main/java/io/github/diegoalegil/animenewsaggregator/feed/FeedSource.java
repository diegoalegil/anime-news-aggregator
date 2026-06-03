package io.github.diegoalegil.animenewsaggregator.feed;

/**
 * A configured feed to fetch. The format (RSS or Atom) is detected at parse
 * time, so only a display name and URL are required.
 */
public record FeedSource(String name, String url) {
}
