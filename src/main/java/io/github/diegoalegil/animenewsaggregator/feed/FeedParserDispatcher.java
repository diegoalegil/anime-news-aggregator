package io.github.diegoalegil.animenewsaggregator.feed;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.util.List;

/**
 * Loads feed XML and delegates to the first {@link FeedParser} that supports the
 * document's root element, so RSS and Atom feeds are handled transparently.
 */
@Component
public class FeedParserDispatcher {

    private final SecureXmlDocumentLoader loader;
    private final List<FeedParser> parsers;

    public FeedParserDispatcher(SecureXmlDocumentLoader loader, List<FeedParser> parsers) {
        this.loader = loader;
        this.parsers = parsers;
    }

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
