package io.github.diegoalegil.animenewsaggregator.feed;

/**
 * Thrown when a feed document cannot be parsed (not well-formed XML, or no
 * parser supports its format). A single malformed item never triggers this;
 * only a document-level failure does.
 */
public class FeedParseException extends RuntimeException {

    public FeedParseException(String message) {
        super(message);
    }

    public FeedParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
