package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.TestcontainersConfiguration;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItemRepository;
import io.github.diegoalegil.animenewsaggregator.support.HashGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, NewsItemService.class, NewsDeduplicationService.class, HashGenerator.class})
class NewsItemServiceTest {

    private static final OffsetDateTime T1 = OffsetDateTime.of(2026, 6, 1, 9, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime T2 = OffsetDateTime.of(2026, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC);

    @Autowired
    private NewsItemService service;

    @Autowired
    private NewsItemRepository repository;

    @Test
    void insertsNewItems() {
        UpsertResult result = service.upsertAll(List.of(item("k1", "First", "h1", T1), item("k2", "Second", "h2", T1)));

        assertThat(result.inserted()).isEqualTo(2);
        assertThat(repository.count()).isEqualTo(2);
    }

    @Test
    void isIdempotentWhenContentUnchanged() {
        service.upsertAll(List.of(item("k1", "Title", "h1", T1)));

        UpsertResult second = service.upsertAll(List.of(item("k1", "Title", "h1", T2)));

        assertThat(second.inserted()).isZero();
        assertThat(second.unchanged()).isEqualTo(1);
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void updatesWhenContentHashChangesAndBumpsUpdatedAt() {
        service.upsertAll(List.of(item("k1", "Old Title", "oldhash", T1)));

        UpsertResult result = service.upsertAll(List.of(item("k1", "New Title", "newhash", T2)));

        assertThat(result.updated()).isEqualTo(1);
        NewsItem stored = repository.findByDeduplicationKey("k1").orElseThrow();
        assertThat(stored.getTitle()).isEqualTo("New Title");
        assertThat(stored.getPublishedAt()).isEqualTo(T1);
        assertThat(stored.getUpdatedAt()).isEqualTo(T2);
    }

    @Test
    void collapsesDuplicateKeysWithinBatch() {
        UpsertResult result = service.upsertAll(List.of(item("dup", "A", "h1", T1), item("dup", "B", "h2", T2)));

        assertThat(result.inserted()).isEqualTo(1);
        assertThat(repository.count()).isEqualTo(1);
    }

    private static NewsItem item(String key, String title, String contentHash, OffsetDateTime fetchedAt) {
        return NewsItem.builder()
                .title(title)
                .normalizedTitle(title.toLowerCase())
                .slug("slug-" + key)
                .sourceName("Source")
                .canonicalUrl("https://example.com/" + key)
                .publishedAt(T1)
                .fetchedAt(fetchedAt)
                .updatedAt(fetchedAt)
                .contentHash(contentHash)
                .deduplicationKey(key)
                .build();
    }
}
