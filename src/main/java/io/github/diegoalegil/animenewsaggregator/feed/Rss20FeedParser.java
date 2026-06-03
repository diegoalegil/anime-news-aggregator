package io.github.diegoalegil.animenewsaggregator.feed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static io.github.diegoalegil.animenewsaggregator.feed.DomSupport.attr;
import static io.github.diegoalegil.animenewsaggregator.feed.DomSupport.childText;
import static io.github.diegoalegil.animenewsaggregator.feed.DomSupport.firstChild;
import static io.github.diegoalegil.animenewsaggregator.feed.DomSupport.firstNonBlank;
import static io.github.diegoalegil.animenewsaggregator.feed.DomSupport.localName;

/**
 * Parses RSS 2.0 feeds. Handles the common extension namespaces seen in anime
 * feeds: {@code media:thumbnail}/{@code media:content} for images,
 * {@code dc:creator} for authors and {@code content:encoded} for full content.
 * Items without any usable identifier are skipped, and a malformed item never
 * aborts the document.
 */
@Component
public class Rss20FeedParser implements FeedParser {

    private static final Logger log = LoggerFactory.getLogger(Rss20FeedParser.class);

    private static final String MEDIA_NS = "http://search.yahoo.com/mrss/";
    private static final String DC_NS = "http://purl.org/dc/elements/1.1/";
    private static final String CONTENT_NS = "http://purl.org/rss/1.0/modules/content/";

    private final FeedDateParser dateParser;

    public Rss20FeedParser(FeedDateParser dateParser) {
        this.dateParser = dateParser;
    }

    @Override
    public boolean supports(Element rootElement) {
        return "rss".equalsIgnoreCase(localName(rootElement));
    }

    @Override
    public List<FeedItem> parse(Document document) {
        List<FeedItem> items = new ArrayList<>();
        NodeList nodes = document.getElementsByTagName("item");
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            try {
                FeedItem item = parseItem((Element) node);
                if (item == null) {
                    log.debug("Skipping RSS item without title, link or guid");
                } else {
                    items.add(item);
                }
            } catch (RuntimeException e) {
                log.warn("Skipping malformed RSS item: {}", e.toString());
            }
        }
        return items;
    }

    private FeedItem parseItem(Element item) {
        String title = childText(item, "title");
        String link = childText(item, "link");
        String guid = childText(item, "guid");
        if (title == null && link == null && guid == null) {
            return null;
        }
        OffsetDateTime publishedAt = dateParser.parseRfc822(childText(item, "pubDate"));
        return FeedItem.builder()
                .title(title)
                .link(link)
                .guid(guid)
                .summary(firstNonBlank(childText(item, CONTENT_NS, "encoded"), childText(item, "description")))
                .author(firstNonBlank(childText(item, "author"), childText(item, DC_NS, "creator")))
                .imageUrl(extractImage(item))
                .publishedAt(publishedAt)
                .build();
    }

    private static String extractImage(Element item) {
        Element thumbnail = firstChild(item, MEDIA_NS, "thumbnail");
        if (thumbnail != null) {
            // Standard feeds use a url attribute; MyAnimeList puts the URL as text.
            String url = firstNonBlank(attr(thumbnail, "url"), thumbnail.getTextContent());
            if (url != null) {
                return url;
            }
        }
        Element mediaContent = firstChild(item, MEDIA_NS, "content");
        if (mediaContent != null) {
            String url = attr(mediaContent, "url");
            if (url != null) {
                return url;
            }
        }
        Element enclosure = firstChild(item, null, "enclosure");
        if (enclosure != null) {
            String url = attr(enclosure, "url");
            String type = attr(enclosure, "type");
            if (url != null && (type == null || type.startsWith("image"))) {
                return url;
            }
        }
        return null;
    }
}
