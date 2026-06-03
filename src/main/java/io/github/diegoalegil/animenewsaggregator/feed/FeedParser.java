package io.github.diegoalegil.animenewsaggregator.feed;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.util.List;

/**
 * Parses a feed document into {@link FeedItem}s. Each implementation handles one
 * feed format and declares which document root elements it supports, so a
 * dispatcher can select the right one. Implementations must skip malformed
 * individual items rather than failing the whole document.
 */
public interface FeedParser {

    /**
     * Whether this parser can handle a document with the given root element.
     */
    boolean supports(Element rootElement);

    /**
     * Parses all well-formed items from the document.
     */
    List<FeedItem> parse(Document document);
}
