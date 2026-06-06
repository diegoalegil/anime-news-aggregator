package io.github.diegoalegil.animefeed;

import io.github.diegoalegil.animefeed.model.FeedSource;
import io.github.diegoalegil.animefeed.model.NormalizedItem;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FeedIngestorTest {

    private final FeedIngestor ingestor = FeedIngestor.createDefault();
    private final FeedSource source = new FeedSource("Sample", "https://example.com/feed.xml");
    private final OffsetDateTime fetchedAt = OffsetDateTime.parse("2026-06-04T00:00:00Z");

    @Test
    void ingestBytesMapsToNormalizedItems() {
        List<NormalizedItem> items =
                ingestor.ingestBytes(source, FeedFixtures.bytes("rss-sample.xml"), fetchedAt);

        assertThat(items).hasSize(2);

        NormalizedItem first = items.get(0);
        assertThat(first.title()).isEqualTo("First Anime Announcement");
        assertThat(first.normalizedTitle()).isEqualTo("first anime announcement");
        assertThat(first.slug()).isEqualTo("first-anime-announcement");
        assertThat(first.sourceName()).isEqualTo("Sample");
        assertThat(first.sourceUrl()).isEqualTo("https://example.com/feed.xml");
        assertThat(first.originalUrl()).isEqualTo("https://example.com/news/first");
        assertThat(first.canonicalUrl()).isEqualTo("https://example.com/news/first");
        assertThat(first.deduplicationKey()).isNotBlank();
        assertThat(first.contentHash()).isNotBlank();
        assertThat(first.publishedAt()).isNotNull();
        assertThat(first.fetchedAt()).isEqualTo(fetchedAt);
    }

    @Test
    void appliesUntitledAndPublishedFallbacks() {
        String xml = "<?xml version=\"1.0\"?><rss version=\"2.0\"><channel>"
                + "<item><link>https://example.com/x</link></item>"
                + "</channel></rss>";

        List<NormalizedItem> items =
                ingestor.ingestBytes(source, xml.getBytes(StandardCharsets.UTF_8), fetchedAt);

        assertThat(items).singleElement().satisfies(item -> {
            assertThat(item.title()).isEqualTo("Untitled");
            assertThat(item.publishedAt()).isEqualTo(fetchedAt); // no pubDate -> falls back to fetchedAt
            assertThat(item.canonicalUrl()).isEqualTo("https://example.com/x");
        });
    }
}
