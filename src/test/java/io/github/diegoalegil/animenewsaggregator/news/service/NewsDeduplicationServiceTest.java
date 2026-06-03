package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.support.HashGenerator;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NewsDeduplicationServiceTest {

    private final NewsDeduplicationService service = new NewsDeduplicationService(new HashGenerator());

    @Test
    void usesCanonicalUrlWhenPresent() {
        String fromUrl = service.buildDeduplicationKey("https://example.com/a", "Source", "title");
        String sameUrl = service.buildDeduplicationKey("https://example.com/a", "Other", "different");

        assertThat(fromUrl).isEqualTo(sameUrl);
    }

    @Test
    void fallsBackToSourceAndTitleWhenUrlMissing() {
        String blank = service.buildDeduplicationKey("  ", "Source", "a title");
        String nullUrl = service.buildDeduplicationKey(null, "Source", "a title");

        assertThat(blank).isEqualTo(nullUrl);
    }

    @Test
    void urlAndTitleKeysDoNotCollide() {
        String urlKey = service.buildDeduplicationKey("Source", null, null);
        String titleKey = service.buildDeduplicationKey(null, "Source", "");

        assertThat(urlKey).isNotEqualTo(titleKey);
    }

    @Test
    void collapseKeepsMostRecentPerKeyAndPreservesDistinctKeys() {
        NewsItem older = item("dup", OffsetDateTime.of(2026, 6, 1, 9, 0, 0, 0, ZoneOffset.UTC), "Older");
        NewsItem newer = item("dup", OffsetDateTime.of(2026, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), "Newer");
        NewsItem other = item("other", OffsetDateTime.of(2026, 6, 1, 8, 0, 0, 0, ZoneOffset.UTC), "Other");

        List<NewsItem> collapsed = service.collapseByKey(List.of(older, newer, other));

        assertThat(collapsed).hasSize(2);
        assertThat(collapsed).extracting(NewsItem::getDeduplicationKey).containsExactlyInAnyOrder("dup", "other");
        NewsItem keptDup = collapsed.stream().filter(i -> i.getDeduplicationKey().equals("dup")).findFirst().orElseThrow();
        assertThat(keptDup.getTitle()).isEqualTo("Newer");
    }

    private static NewsItem item(String dedupKey, OffsetDateTime publishedAt, String title) {
        return NewsItem.builder()
                .title(title)
                .normalizedTitle(title.toLowerCase())
                .slug("slug")
                .sourceName("Source")
                .publishedAt(publishedAt)
                .fetchedAt(publishedAt)
                .updatedAt(publishedAt)
                .contentHash("hash")
                .deduplicationKey(dedupKey)
                .build();
    }
}
