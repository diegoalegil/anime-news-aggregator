package io.github.diegoalegil.animefeed.parse;

import io.github.diegoalegil.animefeed.FeedFixtures;
import io.github.diegoalegil.animefeed.FeedParseException;
import io.github.diegoalegil.animefeed.model.FeedItem;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeedParserDispatcherTest {

    private final FeedParserDispatcher dispatcher = new FeedParserDispatcher();

    private List<FeedItem> parse(String fixture) {
        return dispatcher.parse(FeedFixtures.bytes(fixture));
    }

    @Test
    void parsesRss2WithExtensions() {
        List<FeedItem> items = parse("rss-sample.xml");

        assertThat(items).hasSize(2);

        FeedItem first = items.get(0);
        assertThat(first.title()).isEqualTo("First Anime Announcement");
        assertThat(first.link()).isEqualTo("https://example.com/news/first");
        assertThat(first.imageUrl()).isEqualTo("https://example.com/img/first.jpg"); // enclosure
        assertThat(first.publishedAt()).isNotNull();

        FeedItem second = items.get(1);
        assertThat(second.summary()).contains("Full"); // content:encoded preferred over description
        assertThat(second.author()).isEqualTo("Jane Doe"); // dc:creator
        assertThat(second.imageUrl()).isEqualTo("https://example.com/img/second.png"); // media:content
    }

    @Test
    void parsesAtom() {
        List<FeedItem> items = parse("atom-sample.xml");

        assertThat(items).hasSize(2);

        FeedItem one = items.get(0);
        assertThat(one.title()).isEqualTo("Atom Entry One");
        assertThat(one.link()).isEqualTo("https://example.com/atom/one"); // rel=alternate
        assertThat(one.summary()).contains("Full atom content"); // content preferred over summary
        assertThat(one.author()).isEqualTo("Atom Author");
        assertThat(one.imageUrl()).isEqualTo("https://example.com/atom/one.jpg"); // media:thumbnail
        assertThat(one.publishedAt()).isNotNull();

        FeedItem two = items.get(1);
        assertThat(two.summary()).isEqualTo("Only summary, no content.");
        assertThat(two.imageUrl()).isEqualTo("https://example.com/atom/two.jpg"); // enclosure link
        assertThat(two.publishedAt()).isNotNull(); // falls back to <updated>
    }

    @Test
    void readsMediaThumbnailUrlFromTextContent() {
        List<FeedItem> items = parse("rss-media-thumbnail.xml");

        assertThat(items).singleElement()
                .extracting(FeedItem::imageUrl)
                .isEqualTo("https://cdn.example.net/img/thumb.jpg");
    }

    @Test
    void skipsItemWithoutIdentifierButKeepsTheRest() {
        List<FeedItem> items = parse("rss-malformed-item.xml");

        assertThat(items).singleElement()
                .extracting(FeedItem::title)
                .isEqualTo("Good Item");
    }

    @Test
    void unsupportedRootRaisesParseException() {
        assertThatThrownBy(() -> parse("unsupported-root.xml"))
                .isInstanceOf(FeedParseException.class)
                .hasMessageContaining("Unsupported feed format");
    }

    @Test
    void notWellFormedRaisesParseException() {
        assertThatThrownBy(() -> parse("not-well-formed.xml"))
                .isInstanceOf(FeedParseException.class);
    }

    @Test
    void billionLaughsBlockedByDisabledDtd() {
        assertThatThrownBy(() -> parse("billion-laughs.xml"))
                .isInstanceOf(FeedParseException.class);
    }

    @Test
    void xxeDoctypeBlocked() {
        assertThatThrownBy(() -> parse("xxe-doctype.xml"))
                .isInstanceOf(FeedParseException.class);
    }
}
