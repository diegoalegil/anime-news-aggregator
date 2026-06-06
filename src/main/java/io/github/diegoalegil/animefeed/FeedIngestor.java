package io.github.diegoalegil.animefeed;

import io.github.diegoalegil.animefeed.http.FeedClient;
import io.github.diegoalegil.animefeed.model.FeedItem;
import io.github.diegoalegil.animefeed.model.FeedSource;
import io.github.diegoalegil.animefeed.model.NormalizedItem;
import io.github.diegoalegil.animefeed.parse.FeedParserDispatcher;
import io.github.diegoalegil.animefeed.text.DeduplicationKeyBuilder;
import io.github.diegoalegil.animefeed.text.SlugGenerator;
import io.github.diegoalegil.animefeed.text.TextNormalizer;
import io.github.diegoalegil.animefeed.text.UrlNormalizer;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * The recommended entry point: fetches a feed, parses it (RSS 2.0 or Atom,
 * auto-detected), and normalizes each item into a deduplication-ready
 * {@link NormalizedItem}.
 *
 * <p>Instances are immutable and thread-safe; create one with
 * {@link #createDefault()} and reuse it. Document-level failures propagate as
 * {@link FeedFetchException} (HTTP) or {@link FeedParseException} (XML);
 * individual malformed items are skipped, never aborting the batch.
 *
 * <p>This library stops at normalization and deduplication. Persistence,
 * translation, publication status and scheduling are the caller's concern.
 */
public final class FeedIngestor {

    private static final String UNTITLED = "Untitled";

    private final FeedClient feedClient;
    private final FeedParserDispatcher parserDispatcher;
    private final Clock clock;

    /**
     * Creates an ingestor from explicit collaborators.
     *
     * @param feedClient       the HTTP client used to fetch feeds
     * @param parserDispatcher the RSS/Atom parser
     * @param clock            the clock used to stamp {@code fetchedAt}
     */
    public FeedIngestor(FeedClient feedClient, FeedParserDispatcher parserDispatcher, Clock clock) {
        this.feedClient = feedClient;
        this.parserDispatcher = parserDispatcher;
        this.clock = clock;
    }

    /**
     * Creates an ingestor with default HTTP settings and a UTC clock.
     *
     * @return a ready-to-use ingestor
     */
    public static FeedIngestor createDefault() {
        return new FeedIngestor(new FeedClient(), new FeedParserDispatcher(), Clock.systemUTC());
    }

    /**
     * Fetches, parses and normalizes a feed.
     *
     * @param source the feed to ingest
     * @return the normalized items (never {@code null}; may be empty)
     * @throws FeedFetchException on an HTTP failure
     * @throws FeedParseException if the document is not well-formed or unsupported
     */
    public List<NormalizedItem> ingest(FeedSource source) {
        OffsetDateTime fetchedAt = OffsetDateTime.now(clock);
        List<FeedItem> items = parserDispatcher.parse(feedClient.fetch(source.url()));
        return normalize(items, source, fetchedAt);
    }

    /**
     * Parses and normalizes feed bytes you already have, with no network access.
     * Useful for tests, caches, or feeds fetched by other means.
     *
     * @param source    the source metadata to attribute the items to
     * @param xml       the raw feed bytes
     * @param fetchedAt the timestamp to record as the fetch time
     * @return the normalized items (never {@code null}; may be empty)
     * @throws FeedParseException if the document is not well-formed or unsupported
     */
    public List<NormalizedItem> ingestBytes(FeedSource source, byte[] xml, OffsetDateTime fetchedAt) {
        return normalize(parserDispatcher.parse(xml), source, fetchedAt);
    }

    /**
     * Fetches and parses a feed into raw {@link FeedItem}s, without normalization.
     *
     * @param source the feed to fetch
     * @return the raw items (never {@code null}; may be empty)
     * @throws FeedFetchException on an HTTP failure
     * @throws FeedParseException if the document is not well-formed or unsupported
     */
    public List<FeedItem> fetchAndParse(FeedSource source) {
        return parserDispatcher.parse(feedClient.fetch(source.url()));
    }

    private List<NormalizedItem> normalize(List<FeedItem> items, FeedSource source, OffsetDateTime fetchedAt) {
        return items.stream().map(item -> toNormalized(item, source, fetchedAt)).toList();
    }

    private static NormalizedItem toNormalized(FeedItem item, FeedSource source, OffsetDateTime fetchedAt) {
        String canonicalUrl = UrlNormalizer.normalize(item.link()).orElse(null);
        String normalizedTitle = TextNormalizer.normalizeTitle(item.title());
        OffsetDateTime publishedAt = item.publishedAt() != null ? item.publishedAt() : fetchedAt;

        return NormalizedItem.builder()
                .title(hasText(item.title()) ? item.title() : UNTITLED)
                .normalizedTitle(normalizedTitle)
                .slug(SlugGenerator.slugify(item.title()))
                .summary(item.summary())
                .author(item.author())
                .imageUrl(item.imageUrl())
                .sourceName(source.name())
                .sourceUrl(source.url())
                .originalUrl(item.link())
                .canonicalUrl(canonicalUrl)
                .externalId(item.guid())
                .contentHash(TextNormalizer.contentHash(normalizedTitle, item.summary()))
                .deduplicationKey(DeduplicationKeyBuilder.build(canonicalUrl, source.name(), normalizedTitle))
                .publishedAt(publishedAt)
                .fetchedAt(fetchedAt)
                .build();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
