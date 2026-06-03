package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.feed.FeedClient;
import io.github.diegoalegil.animenewsaggregator.feed.FeedFetchException;
import io.github.diegoalegil.animenewsaggregator.feed.FeedItem;
import io.github.diegoalegil.animenewsaggregator.feed.FeedParserDispatcher;
import io.github.diegoalegil.animenewsaggregator.feed.FeedSource;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.support.HashGenerator;
import io.github.diegoalegil.animenewsaggregator.support.SlugGenerator;
import io.github.diegoalegil.animenewsaggregator.support.UrlNormalizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewsAggregationServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-03T12:00:00Z"), ZoneOffset.UTC);
    private static final OffsetDateTime NOW = OffsetDateTime.now(CLOCK);

    @Mock
    private FeedClient feedClient;
    @Mock
    private FeedParserDispatcher parserDispatcher;
    @Mock
    private NewsItemService newsItemService;

    private NewsAggregationService service;

    @BeforeEach
    void setUp() {
        HashGenerator hashGenerator = new HashGenerator();
        service = new NewsAggregationService(
                feedClient,
                parserDispatcher,
                new NewsNormalizer(hashGenerator),
                new UrlNormalizer(),
                new SlugGenerator(),
                new NewsDeduplicationService(hashGenerator),
                newsItemService,
                CLOCK);
    }

    @Test
    void aggregatesStatisticsAcrossSources() {
        FeedSource source = new FeedSource("Test", "https://example.com/feed");
        when(feedClient.fetch(source.url())).thenReturn("<rss/>".getBytes());
        when(parserDispatcher.parse(any())).thenReturn(List.of(
                FeedItem.builder().title("One").link("https://example.com/1").publishedAt(NOW).build(),
                FeedItem.builder().title("Two").link("https://example.com/2").publishedAt(NOW).build()));
        when(newsItemService.upsertAll(anyList())).thenReturn(new UpsertResult(2, 0, 0));

        RefreshStats stats = service.refresh(List.of(source));

        assertThat(stats.sourcesProcessed()).isEqualTo(1);
        assertThat(stats.sourcesFailed()).isZero();
        assertThat(stats.itemsRead()).isEqualTo(2);
        assertThat(stats.inserted()).isEqualTo(2);
    }

    @Test
    void mapsFeedFieldsAndCanonicalizesUrl() {
        FeedSource source = new FeedSource("Anime Source", "https://example.com/feed");
        when(feedClient.fetch(any())).thenReturn(new byte[0]);
        when(parserDispatcher.parse(any())).thenReturn(List.of(
                FeedItem.builder()
                        .title("Great News!")
                        .link("https://example.com/news?utm_source=x#frag")
                        .guid("guid-1")
                        .summary("A summary")
                        .author("Author")
                        .imageUrl("https://example.com/img.jpg")
                        .publishedAt(OffsetDateTime.parse("2026-06-01T08:00:00Z"))
                        .build()));
        when(newsItemService.upsertAll(anyList())).thenReturn(new UpsertResult(1, 0, 0));

        ArgumentCaptor<List<NewsItem>> captor = ArgumentCaptor.captor();
        service.refresh(List.of(source));
        verify(newsItemService).upsertAll(captor.capture());

        NewsItem item = captor.getValue().get(0);
        assertThat(item.getTitle()).isEqualTo("Great News!");
        assertThat(item.getSourceName()).isEqualTo("Anime Source");
        assertThat(item.getCanonicalUrl()).isEqualTo("https://example.com/news");
        assertThat(item.getExternalId()).isEqualTo("guid-1");
        assertThat(item.getLanguage()).isEqualTo("en");
        assertThat(item.getDeduplicationKey()).isNotBlank();
        assertThat(item.getPublishedAt()).isEqualTo(OffsetDateTime.parse("2026-06-01T08:00:00Z"));
    }

    @Test
    void fallsBackToFetchTimeWhenFeedDateMissing() {
        FeedSource source = new FeedSource("Test", "https://example.com/feed");
        when(feedClient.fetch(any())).thenReturn(new byte[0]);
        when(parserDispatcher.parse(any())).thenReturn(List.of(
                FeedItem.builder().title("No Date").link("https://example.com/x").build()));
        when(newsItemService.upsertAll(anyList())).thenReturn(new UpsertResult(1, 0, 0));

        ArgumentCaptor<List<NewsItem>> captor = ArgumentCaptor.captor();
        service.refresh(List.of(source));
        verify(newsItemService).upsertAll(captor.capture());

        assertThat(captor.getValue().get(0).getPublishedAt()).isEqualTo(NOW);
    }

    @Test
    void continuesWhenOneSourceFails() {
        FeedSource bad = new FeedSource("Bad", "https://bad.example.com/feed");
        FeedSource good = new FeedSource("Good", "https://good.example.com/feed");
        when(feedClient.fetch(bad.url())).thenThrow(new FeedFetchException("boom"));
        when(feedClient.fetch(good.url())).thenReturn(new byte[0]);
        when(parserDispatcher.parse(any())).thenReturn(List.of(
                FeedItem.builder().title("Ok").link("https://good.example.com/1").publishedAt(NOW).build()));
        when(newsItemService.upsertAll(anyList())).thenReturn(new UpsertResult(1, 0, 0));

        RefreshStats stats = service.refresh(List.of(bad, good));

        assertThat(stats.sourcesFailed()).isEqualTo(1);
        assertThat(stats.sourcesProcessed()).isEqualTo(1);
        assertThat(stats.inserted()).isEqualTo(1);
    }
}
