package io.github.diegoalegil.animefeed.parse;

import io.github.diegoalegil.animefeed.FeedParseException;
import io.github.diegoalegil.animefeed.model.FeedItem;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.util.List;

/**
 * Parses RSS 2.0 and Atom feed bytes into {@link FeedItem}s, detecting the format
 * from the document root so both are handled transparently.
 *
 * <p>The XML is loaded with a hardened, XXE-safe parser. A document that is not
 * well-formed, or whose root element matches no supported format, raises a
 * {@link FeedParseException}; individual malformed items are skipped instead.
 *
 * <p>Instances are immutable and thread-safe; a single dispatcher can be shared.
 */
public final class FeedParserDispatcher {

    private final SecureXmlDocumentLoader loader;
    private final List<FeedParser> parsers;

    /**
     * Creates a dispatcher wired with the built-in RSS 2.0 and Atom parsers.
     */
    public FeedParserDispatcher() {
        FeedDateParser dateParser = new FeedDateParser();
        this.loader = new SecureXmlDocumentLoader();
        this.parsers = List.of(new Rss20FeedParser(dateParser), new AtomFeedParser(dateParser));
    }

    /**
     * Parses feed bytes into items.
     *
     * @param xml the raw feed document bytes
     * @return the well-formed items found (never {@code null}; may be empty)
     * @throws FeedParseException if the bytes are not well-formed XML or the feed
     *                            format is unsupported
     */
    public List<FeedItem> parse(byte[] xml) {
        Document document = loader.load(xml);
        Element root = document.getDocumentElement();
        return parsers.stream()
                .filter(parser -> parser.supports(root))
                .findFirst()
                .orElseThrow(() -> new FeedParseException(
                        "Unsupported feed format: root element <" + DomSupport.localName(root) + ">"))
                .parse(document);
    }
}
