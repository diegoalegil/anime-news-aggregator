package io.github.diegoalegil.animefeed;

/**
 * Thrown when a feed document cannot be parsed: the bytes are not well-formed
 * XML, or no parser supports the document's format.
 *
 * <p>A single malformed item never triggers this; such items are skipped. Only a
 * document-level failure raises it.
 */
public class FeedParseException extends RuntimeException {

    /**
     * Creates an exception with the given message.
     *
     * @param message a human-readable description of the failure
     */
    public FeedParseException(String message) {
        super(message);
    }

    /**
     * Creates an exception with the given message and underlying cause.
     *
     * @param message a human-readable description of the failure
     * @param cause   the underlying error (for example a {@code SAXException})
     */
    public FeedParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
