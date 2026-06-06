package io.github.diegoalegil.animefeed.text;

import io.github.diegoalegil.animefeed.model.NormalizedItem;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DeduplicationKeyBuilderTest {

    @Test
    void usesCanonicalUrlWhenPresent() {
        assertThat(DeduplicationKeyBuilder.build("https://x/a", "Src", "title"))
                .isEqualTo(HashGenerator.sha256Hex("url:https://x/a"));
    }

    @Test
    void fallsBackToSourceAndTitleWhenNoUrl() {
        assertThat(DeduplicationKeyBuilder.build(null, "Src", "title"))
                .isEqualTo(HashGenerator.sha256Hex("title:Src|title"));
    }

    @Test
    void urlAndTitleKeysNeverCollide() {
        String urlKey = DeduplicationKeyBuilder.build("value", null, null);
        String titleKey = DeduplicationKeyBuilder.build(null, "value", "");
        assertThat(urlKey).isNotEqualTo(titleKey);
    }

    @Test
    void collapseKeepsMostRecentlyPublished() {
        NormalizedItem older = item("k", "old", OffsetDateTime.parse("2020-01-01T00:00:00Z"));
        NormalizedItem newer = item("k", "new", OffsetDateTime.parse("2021-01-01T00:00:00Z"));

        List<NormalizedItem> collapsed = DeduplicationKeyBuilder.collapseByKey(List.of(older, newer));

        assertThat(collapsed).singleElement()
                .extracting(NormalizedItem::title)
                .isEqualTo("new");
    }

    @Test
    void collapseKeepsDistinctKeys() {
        NormalizedItem a = item("k1", "a", OffsetDateTime.parse("2020-01-01T00:00:00Z"));
        NormalizedItem b = item("k2", "b", OffsetDateTime.parse("2020-01-01T00:00:00Z"));

        assertThat(DeduplicationKeyBuilder.collapseByKey(List.of(a, b))).hasSize(2);
    }

    private static NormalizedItem item(String key, String title, OffsetDateTime publishedAt) {
        return NormalizedItem.builder()
                .deduplicationKey(key)
                .title(title)
                .publishedAt(publishedAt)
                .build();
    }
}
