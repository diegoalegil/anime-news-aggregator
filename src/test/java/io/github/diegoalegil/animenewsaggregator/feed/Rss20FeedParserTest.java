package io.github.diegoalegil.animenewsaggregator.feed;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class Rss20FeedParserTest {

    private final SecureXmlDocumentLoader loader = new SecureXmlDocumentLoader();
    private final Rss20FeedParser parser = new Rss20FeedParser(new FeedDateParser());

    private List<FeedItem> parse(String fixture) {
        return parser.parse(loader.load(FeedFixtures.bytes(fixture)));
    }

    @Test
    void supportsRssRootElement() {
        Document document = loader.load(FeedFixtures.bytes("rss-sample.xml"));
        assertThat(parser.supports(document.getDocumentElement())).isTrue();
    }

    @Test
    void parsesCoreFieldsAndEnclosureImage() {
        FeedItem first = parse("rss-sample.xml").get(0);

        assertThat(first.title()).isEqualTo("First Anime Announcement");
        assertThat(first.link()).isEqualTo("https://example.com/news/first");
        assertThat(first.guid()).isEqualTo("https://example.com/news/first");
        assertThat(first.summary()).isEqualTo("A new anime was announced today.");
        assertThat(first.imageUrl()).isEqualTo("https://example.com/img/first.jpg");
        assertThat(first.publishedAt()).isEqualTo(OffsetDateTime.parse("2026-06-03T14:07:13-04:00"));
    }

    @Test
    void prefersContentEncodedAndReadsDcCreatorAndMediaContent() {
        FeedItem second = parse("rss-sample.xml").get(1);

        assertThat(second.summary()).contains("Full", "HTML", "details");
        assertThat(second.author()).isEqualTo("Jane Doe");
        assertThat(second.imageUrl()).isEqualTo("https://example.com/img/second.png");
    }

    @Test
    void readsMediaThumbnailUrlFromTextContent() {
        FeedItem item = parse("rss-media-thumbnail.xml").get(0);
        assertThat(item.imageUrl()).isEqualTo("https://cdn.example.net/img/thumb.jpg");
    }

    @Test
    void skipsItemsWithoutAnyIdentifierWithoutFailing() {
        List<FeedItem> items = parse("rss-malformed-item.xml");

        assertThat(items).hasSize(1);
        assertThat(items.get(0).title()).isEqualTo("Good Item");
    }
}
