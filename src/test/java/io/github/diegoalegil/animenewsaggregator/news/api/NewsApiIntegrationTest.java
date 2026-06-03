package io.github.diegoalegil.animenewsaggregator.news.api;

import io.github.diegoalegil.animenewsaggregator.TestcontainersConfiguration;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack test: boots the application against a real PostgreSQL (Flyway +
 * Hibernate validate), seeds data through the repository and exercises the API
 * end to end.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Transactional
class NewsApiIntegrationTest {

    private static final OffsetDateTime WHEN = OffsetDateTime.parse("2026-06-01T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NewsItemRepository repository;

    @BeforeEach
    void seed() {
        repository.deleteAll();
        repository.saveAll(List.of(
                item("a", "Naruto returns", OffsetDateTime.parse("2026-06-01T10:00:00Z"), "Anime News Network"),
                item("b", "One Piece movie", OffsetDateTime.parse("2026-06-02T10:00:00Z"), "MyAnimeList"),
                item("c", "Bleach update", OffsetDateTime.parse("2026-06-03T10:00:00Z"), "Anime News Network")));
    }

    @Test
    void listsItemsNewestFirst() throws Exception {
        mockMvc.perform(get("/api/v1/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].title").value("Bleach update"));
    }

    @Test
    void filtersBySource() throws Exception {
        mockMvc.perform(get("/api/v1/news").param("source", "MyAnimeList"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("One Piece movie"));
    }

    @Test
    void searchesByTitleSubstring() throws Exception {
        mockMvc.perform(get("/api/v1/news").param("q", "piece"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("One Piece movie"));
    }

    @Test
    void clampsPageSizeToMaximum() throws Exception {
        repository.deleteAll();
        List<NewsItem> many = new ArrayList<>();
        for (int i = 0; i < 101; i++) {
            many.add(item("k" + i, "Title " + i, WHEN, "Bulk Source"));
        }
        repository.saveAll(many);

        mockMvc.perform(get("/api/v1/news").param("size", "10000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(100));
    }

    @Test
    void returnsProblemDetail404ForUnknownId() throws Exception {
        mockMvc.perform(get("/api/v1/news/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void returnsItemById() throws Exception {
        UUID id = repository.findByDeduplicationKey("a").orElseThrow().getId();

        mockMvc.perform(get("/api/v1/news/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Naruto returns"));
    }

    @Test
    void latestReturnsItems() throws Exception {
        mockMvc.perform(get("/api/v1/news/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    private static NewsItem item(String key, String title, OffsetDateTime publishedAt, String source) {
        return NewsItem.builder()
                .title(title)
                .normalizedTitle(title.toLowerCase())
                .slug("slug-" + key)
                .sourceName(source)
                .canonicalUrl("https://example.com/" + key)
                .publishedAt(publishedAt)
                .fetchedAt(publishedAt)
                .updatedAt(publishedAt)
                .contentHash("hash-" + key)
                .deduplicationKey(key)
                .language("en")
                .build();
    }
}
