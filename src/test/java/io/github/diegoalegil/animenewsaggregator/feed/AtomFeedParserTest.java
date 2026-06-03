package io.github.diegoalegil.animenewsaggregator.feed;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AtomFeedParserTest {

    private final SecureXmlDocumentLoader loader = new SecureXmlDocumentLoader();
    private final AtomFeedParser parser = new AtomFeedParser(new FeedDateParser());

    private List<FeedItem> parseSample() {
        return parser.parse(loader.load(FeedFixtures.bytes("atom-sample.xml")));
    }

    @Test
    void supportsAtomFeedRootButNotRss() {
        Document atom = loader.load(FeedFixtures.bytes("atom-sample.xml"));
        Document rss = loader.load(FeedFixtures.bytes("rss-sample.xml"));

        assertThat(parser.supports(atom.getDocumentElement())).isTrue();
        assertThat(parser.supports(rss.getDocumentElement())).isFalse();
    }

    @Test
    void prefersContentPublishedDateAndMediaThumbnail() {
        FeedItem first = parseSample().get(0);

        assertThat(first.title()).isEqualTo("Atom Entry One");
        assertThat(first.link()).isEqualTo("https://example.com/atom/one");
        assertThat(first.guid()).isEqualTo("urn:uuid:entry-1");
        assertThat(first.summary()).contains("Full atom content");
        assertThat(first.author()).isEqualTo("Atom Author");
        assertThat(first.publishedAt()).isEqualTo(OffsetDateTime.parse("2026-06-03T11:30:00Z"));
        assertThat(first.imageUrl()).isEqualTo("https://example.com/atom/one.jpg");
    }

    @Test
    void fallsBackToSummaryUpdatedDateAndEnclosureImage() {
        FeedItem second = parseSample().get(1);

        assertThat(second.link()).isEqualTo("https://example.com/atom/two");
        assertThat(second.summary()).isEqualTo("Only summary, no content.");
        assertThat(second.publishedAt()).isEqualTo(OffsetDateTime.parse("2026-06-03T10:00:00+09:00"));
        assertThat(second.imageUrl()).isEqualTo("https://example.com/atom/two.jpg");
    }
}
