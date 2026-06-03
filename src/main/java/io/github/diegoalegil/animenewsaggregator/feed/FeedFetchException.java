package io.github.diegoalegil.animenewsaggregator.feed;

/**
 * Thrown when a feed cannot be fetched over HTTP: a network failure, a non-success
 * status, or a response exceeding the configured size limit.
 */
public class FeedFetchException extends RuntimeException {

    public FeedFetchException(String message) {
        super(message);
    }

    public FeedFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
