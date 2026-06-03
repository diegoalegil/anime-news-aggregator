package io.github.diegoalegil.animenewsaggregator.news.api;

import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * API representation of a news item. Built from {@link NewsItem} so the JPA
 * entity never crosses the API boundary; internal fields (hashes, keys) are not
 * exposed.
 */
public record NewsResponse(
        UUID id,
        String title,
        String summary,
        String slug,
        String sourceName,
        String url,
        String imageUrl,
        String author,
        OffsetDateTime publishedAt,
        OffsetDateTime updatedAt,
        String language) {

    public static NewsResponse from(NewsItem item) {
        String url = item.getCanonicalUrl() != null ? item.getCanonicalUrl() : item.getOriginalUrl();
        return new NewsResponse(
                item.getId(),
                item.getTitle(),
                item.getSummary(),
                item.getSlug(),
                item.getSourceName(),
                url,
                item.getImageUrl(),
                item.getAuthor(),
                item.getPublishedAt(),
                item.getUpdatedAt(),
                item.getLanguage());
    }
}
