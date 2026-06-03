package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.feed.FeedClient;
import io.github.diegoalegil.animenewsaggregator.feed.FeedItem;
import io.github.diegoalegil.animenewsaggregator.feed.FeedParserDispatcher;
import io.github.diegoalegil.animenewsaggregator.feed.FeedSource;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.support.SlugGenerator;
import io.github.diegoalegil.animenewsaggregator.support.UrlNormalizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Orchestrates a refresh: for each source it fetches, parses, maps, deduplicates
 * and persists items. Each source is processed independently and persisted in its
 * own transaction, so one failing source neither aborts the run nor rolls back
 * the others.
 */
@Service
public class NewsAggregationService {

    private static final Logger log = LoggerFactory.getLogger(NewsAggregationService.class);
    private static final String DEFAULT_LANGUAGE = "en";
    private static final String UNTITLED = "Untitled";

    private final FeedClient feedClient;
    private final FeedParserDispatcher parserDispatcher;
    private final NewsNormalizer normalizer;
    private final UrlNormalizer urlNormalizer;
    private final SlugGenerator slugGenerator;
    private final NewsDeduplicationService deduplicationService;
    private final NewsItemService newsItemService;
    private final Clock clock;

    public NewsAggregationService(FeedClient feedClient,
                                  FeedParserDispatcher parserDispatcher,
                                  NewsNormalizer normalizer,
                                  UrlNormalizer urlNormalizer,
                                  SlugGenerator slugGenerator,
                                  NewsDeduplicationService deduplicationService,
                                  NewsItemService newsItemService,
                                  Clock clock) {
        this.feedClient = feedClient;
        this.parserDispatcher = parserDispatcher;
        this.normalizer = normalizer;
        this.urlNormalizer = urlNormalizer;
        this.slugGenerator = slugGenerator;
        this.deduplicationService = deduplicationService;
        this.newsItemService = newsItemService;
        this.clock = clock;
    }

    public RefreshStats refresh(List<FeedSource> sources) {
        int processed = 0;
        int failed = 0;
        int itemsRead = 0;
        int inserted = 0;
        int updated = 0;
        int unchanged = 0;

        for (FeedSource source : sources) {
            try {
                List<FeedItem> feedItems = parserDispatcher.parse(feedClient.fetch(source.url()));
                OffsetDateTime fetchedAt = OffsetDateTime.now(clock);
                List<NewsItem> candidates = feedItems.stream()
                        .map(feedItem -> toNewsItem(feedItem, source, fetchedAt))
                        .toList();

                UpsertResult result = newsItemService.upsertAll(candidates);
                itemsRead += feedItems.size();
                inserted += result.inserted();
                updated += result.updated();
                unchanged += result.unchanged();
                processed++;
                log.info("Source '{}': read {}, inserted {}, updated {}, unchanged {}",
                        source.name(), feedItems.size(), result.inserted(), result.updated(), result.unchanged());
            } catch (RuntimeException e) {
                failed++;
                log.warn("Failed to refresh source '{}' ({}): {}", source.name(), source.url(), e.toString());
            }
        }

        RefreshStats stats = new RefreshStats(processed, failed, itemsRead, inserted, updated, unchanged);
        log.info("Refresh finished: {} sources processed, {} failed, {} read, {} saved ({} new, {} updated), {} unchanged",
                stats.sourcesProcessed(), stats.sourcesFailed(), stats.itemsRead(),
                stats.saved(), stats.inserted(), stats.updated(), stats.unchanged());
        return stats;
    }

    private NewsItem toNewsItem(FeedItem feedItem, FeedSource source, OffsetDateTime fetchedAt) {
        String canonicalUrl = urlNormalizer.normalize(feedItem.link()).orElse(null);
        String normalizedTitle = normalizer.normalizeTitle(feedItem.title());
        OffsetDateTime publishedAt = feedItem.publishedAt() != null ? feedItem.publishedAt() : fetchedAt;

        return NewsItem.builder()
                .title(hasText(feedItem.title()) ? feedItem.title() : UNTITLED)
                .normalizedTitle(normalizedTitle)
                .slug(slugGenerator.slugify(feedItem.title()))
                .summary(feedItem.summary())
                .sourceName(source.name())
                .sourceUrl(source.url())
                .originalUrl(feedItem.link())
                .canonicalUrl(canonicalUrl)
                .imageUrl(feedItem.imageUrl())
                .author(feedItem.author())
                .publishedAt(publishedAt)
                .fetchedAt(fetchedAt)
                .updatedAt(fetchedAt)
                .externalId(feedItem.guid())
                .contentHash(normalizer.contentHash(normalizedTitle, feedItem.summary()))
                .deduplicationKey(deduplicationService.buildDeduplicationKey(canonicalUrl, source.name(), normalizedTitle))
                .language(DEFAULT_LANGUAGE)
                .build();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
