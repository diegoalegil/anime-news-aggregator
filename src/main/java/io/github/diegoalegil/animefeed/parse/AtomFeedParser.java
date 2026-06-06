package io.github.diegoalegil.animefeed.parse;

import io.github.diegoalegil.animefeed.model.FeedItem;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static io.github.diegoalegil.animefeed.parse.DomSupport.attr;
import static io.github.diegoalegil.animefeed.parse.DomSupport.childElements;
import static io.github.diegoalegil.animefeed.parse.DomSupport.childText;
import static io.github.diegoalegil.animefeed.parse.DomSupport.firstChild;
import static io.github.diegoalegil.animefeed.parse.DomSupport.firstNonBlank;
import static io.github.diegoalegil.animefeed.parse.DomSupport.localName;

/**
 * Parses Atom 1.0 feeds. Links come from {@code <link>} attributes (preferring
 * {@code rel="alternate"}), full content is preferred over the summary, and the
 * publish date is taken from {@code <published>} falling back to {@code <updated>}.
 * Images come from media extensions or an enclosure link.
 */
final class AtomFeedParser implements FeedParser {

    private static final Logger LOG = System.getLogger(AtomFeedParser.class.getName());

    private static final String ATOM_NS = "http://www.w3.org/2005/Atom";
    private static final String MEDIA_NS = "http://search.yahoo.com/mrss/";

    private final FeedDateParser dateParser;

    AtomFeedParser(FeedDateParser dateParser) {
        this.dateParser = dateParser;
    }

    @Override
    public boolean supports(Element rootElement) {
        return "feed".equalsIgnoreCase(localName(rootElement)) && ATOM_NS.equals(rootElement.getNamespaceURI());
    }

    @Override
    public List<FeedItem> parse(Document document) {
        List<FeedItem> items = new ArrayList<>();
        NodeList entries = document.getElementsByTagNameNS(ATOM_NS, "entry");
        for (int i = 0; i < entries.getLength(); i++) {
            Node node = entries.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            try {
                FeedItem item = parseEntry((Element) node);
                if (item == null) {
                    LOG.log(Level.DEBUG, "Skipping Atom entry without title, link or id");
                } else {
                    items.add(item);
                }
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, () -> "Skipping malformed Atom entry: " + e);
            }
        }
        return items;
    }

    private FeedItem parseEntry(Element entry) {
        String title = childText(entry, ATOM_NS, "title");
        String link = extractLink(entry);
        String id = childText(entry, ATOM_NS, "id");
        if (title == null && link == null && id == null) {
            return null;
        }
        OffsetDateTime publishedAt = dateParser.parseRfc3339(
                firstNonBlank(childText(entry, ATOM_NS, "published"), childText(entry, ATOM_NS, "updated")));
        return FeedItem.builder()
                .title(title)
                .link(link)
                .guid(id)
                .summary(firstNonBlank(childText(entry, ATOM_NS, "content"), childText(entry, ATOM_NS, "summary")))
                .author(extractAuthor(entry))
                .imageUrl(extractImage(entry))
                .publishedAt(publishedAt)
                .build();
    }

    private static String extractLink(Element entry) {
        String fallback = null;
        for (Element link : childElements(entry, ATOM_NS, "link")) {
            String href = attr(link, "href");
            if (href == null) {
                continue;
            }
            String rel = attr(link, "rel");
            if (rel == null || rel.equals("alternate")) {
                return href;
            }
            if (fallback == null && !rel.equals("enclosure") && !rel.equals("self")) {
                fallback = href;
            }
        }
        return fallback;
    }

    private static String extractAuthor(Element entry) {
        Element author = firstChild(entry, ATOM_NS, "author");
        return author == null ? null : childText(author, ATOM_NS, "name");
    }

    private static String extractImage(Element entry) {
        Element thumbnail = firstChild(entry, MEDIA_NS, "thumbnail");
        if (thumbnail != null) {
            String url = firstNonBlank(attr(thumbnail, "url"), thumbnail.getTextContent());
            if (url != null) {
                return url;
            }
        }
        Element mediaContent = firstChild(entry, MEDIA_NS, "content");
        if (mediaContent != null) {
            String url = attr(mediaContent, "url");
            if (url != null) {
                return url;
            }
        }
        for (Element link : childElements(entry, ATOM_NS, "link")) {
            if ("enclosure".equals(attr(link, "rel"))) {
                String href = attr(link, "href");
                String type = attr(link, "type");
                if (href != null && (type == null || type.startsWith("image"))) {
                    return href;
                }
            }
        }
        return null;
    }
}
