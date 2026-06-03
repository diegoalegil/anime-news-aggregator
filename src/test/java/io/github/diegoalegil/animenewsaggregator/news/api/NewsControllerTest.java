package io.github.diegoalegil.animenewsaggregator.news.api;

import io.github.diegoalegil.animenewsaggregator.config.AnimeNewsProperties;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.news.service.NewsItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NewsController.class)
@Import(NewsControllerTest.TestConfig.class)
class NewsControllerTest {

    private static final OffsetDateTime WHEN = OffsetDateTime.parse("2026-06-01T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NewsItemService newsItemService;

    @Test
    void listReturnsPageOfItems() throws Exception {
        when(newsItemService.search(any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(sampleItem())));

        mockMvc.perform(get("/api/v1/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Sample Title"))
                .andExpect(jsonPath("$.content[0].url").value("https://example.com/a"));
    }

    @Test
    void byIdReturnsItem() throws Exception {
        UUID id = UUID.randomUUID();
        when(newsItemService.findById(id)).thenReturn(Optional.of(sampleItem()));

        mockMvc.perform(get("/api/v1/news/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Sample Title"));
    }

    @Test
    void byIdReturnsProblemDetail404WhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        when(newsItemService.findById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/news/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("News item not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void byIdReturnsBadRequestForNonUuid() throws Exception {
        mockMvc.perform(get("/api/v1/news/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void listReturnsBadRequestWhenFromAfterTo() throws Exception {
        mockMvc.perform(get("/api/v1/news")
                        .param("from", "2026-06-02T00:00:00Z")
                        .param("to", "2026-06-01T00:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void latestReturnsItems() throws Exception {
        when(newsItemService.latest(10)).thenReturn(List.of(sampleItem()));

        mockMvc.perform(get("/api/v1/news/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Sample Title"));
    }

    private static NewsItem sampleItem() {
        return NewsItem.builder()
                .title("Sample Title")
                .normalizedTitle("sample title")
                .slug("sample-title")
                .summary("A summary")
                .sourceName("Test Source")
                .canonicalUrl("https://example.com/a")
                .publishedAt(WHEN)
                .fetchedAt(WHEN)
                .updatedAt(WHEN)
                .contentHash("hash")
                .deduplicationKey("key")
                .language("en")
                .build();
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        AnimeNewsProperties animeNewsProperties() {
            return new AnimeNewsProperties(null, List.of(), 10);
        }
    }
}
