package io.github.diegoalegil.animenewsaggregator.news.api;

import java.util.UUID;

/**
 * Thrown when a news item is requested by an id that does not exist.
 */
public class NewsItemNotFoundException extends RuntimeException {

    public NewsItemNotFoundException(UUID id) {
        super("No news item found with id " + id);
    }
}
