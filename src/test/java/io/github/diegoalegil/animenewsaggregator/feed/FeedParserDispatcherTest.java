package io.github.diegoalegil.animenewsaggregator.feed;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeedParserDispatcherTest {

    private final FeedParserDispatcher dispatcher = new FeedParserDispatcher(
            new SecureXmlDocumentLoader(),
            List.of(new Rss20FeedParser(new FeedDateParser()), new AtomFeedParser(new FeedDateParser())));

    @Test
    void dispatchesRssFeed() {
        assertThat(dispatcher.parse(FeedFixtures.bytes("rss-sample.xml"))).hasSize(2);
    }

    @Test
    void dispatchesAtomFeed() {
        List<FeedItem> items = dispatcher.parse(FeedFixtures.bytes("atom-sample.xml"));

        assertThat(items).hasSize(2);
        assertThat(items.get(0).guid()).isEqualTo("urn:uuid:entry-1");
    }

    @Test
    void rejectsUnsupportedRootElement() {
        assertThatThrownBy(() -> dispatcher.parse(FeedFixtures.bytes("unsupported-root.xml")))
                .isInstanceOf(FeedParseException.class);
    }

    @Test
    void propagatesNotWellFormedXmlAsParseException() {
        assertThatThrownBy(() -> dispatcher.parse(FeedFixtures.bytes("not-well-formed.xml")))
                .isInstanceOf(FeedParseException.class);
    }
}
