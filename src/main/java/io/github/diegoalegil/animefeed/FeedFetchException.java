package io.github.diegoalegil.animefeed;

/**
 * Thrown when a feed cannot be fetched over HTTP: a network failure, a
 * non-success status code, or a response exceeding the configured size limit.
 *
 * <p>This is an unchecked exception; callers may let it propagate or catch it to
 * skip an unreachable source without aborting a multi-source run.
 */
public class FeedFetchException extends RuntimeException {

    /**
     * Creates an exception with the given message.
     *
     * @param message a human-readable description of the failure
     */
    public FeedFetchException(String message) {
        super(message);
    }

    /**
     * Creates an exception with the given message and underlying cause.
     *
     * @param message a human-readable description of the failure
     * @param cause   the underlying error (for example an {@link java.io.IOException})
     */
    public FeedFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
