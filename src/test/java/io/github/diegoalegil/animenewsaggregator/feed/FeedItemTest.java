package io.github.diegoalegil.animenewsaggregator.feed;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class FeedItemTest {

    @Test
    void builderSetsProvidedFieldsAndLeavesOthersNull() {
        OffsetDateTime published = OffsetDateTime.of(2026, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC);

        FeedItem item = FeedItem.builder()
                .title("A Title")
                .link("https://example.com/a")
                .publishedAt(published)
                .build();

        assertThat(item.title()).isEqualTo("A Title");
        assertThat(item.link()).isEqualTo("https://example.com/a");
        assertThat(item.publishedAt()).isEqualTo(published);
        assertThat(item.guid()).isNull();
        assertThat(item.summary()).isNull();
        assertThat(item.author()).isNull();
        assertThat(item.imageUrl()).isNull();
    }
}
