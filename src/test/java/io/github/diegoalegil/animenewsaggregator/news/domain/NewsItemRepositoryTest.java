package io.github.diegoalegil.animenewsaggregator.news.domain;

import io.github.diegoalegil.animenewsaggregator.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class NewsItemRepositoryTest {

    private static final OffsetDateTime WHEN = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);

    @Autowired
    private NewsItemRepository repository;

    private static NewsItem item(String dedupKey, String title) {
        return NewsItem.builder()
                .title(title)
                .normalizedTitle(title.toLowerCase())
                .slug("slug-" + dedupKey)
                .sourceName("Test Source")
                .canonicalUrl("https://example.com/" + dedupKey)
                .publishedAt(WHEN)
                .fetchedAt(WHEN)
                .updatedAt(WHEN)
                .contentHash("hash-" + dedupKey)
                .deduplicationKey(dedupKey)
                .build();
    }

    @Test
    void persistsAndAssignsIdAndTimestamps() {
        NewsItem saved = repository.save(item("k1", "First Story"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent();
        assertThat(repository.findByDeduplicationKey("k1")).isPresent();
    }

    @Test
    void enforcesUniqueDeduplicationKey() {
        repository.saveAndFlush(item("dup", "First"));

        assertThatThrownBy(() -> repository.saveAndFlush(item("dup", "Second")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findsAllByDeduplicationKeyInSingleQuery() {
        repository.save(item("a", "A"));
        repository.save(item("b", "B"));
        repository.save(item("c", "C"));

        List<NewsItem> found = repository.findAllByDeduplicationKeyIn(List.of("a", "c", "missing"));

        assertThat(found)
                .extracting(NewsItem::getDeduplicationKey)
                .containsExactlyInAnyOrder("a", "c");
    }
}
