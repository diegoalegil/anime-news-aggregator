package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.support.HashGenerator;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds deduplication keys and collapses duplicates within a single fetch batch.
 *
 * <p>The key is the canonical URL when available, otherwise a fallback built from
 * the source name and normalized title. The key type is encoded as a prefix
 * ({@code url:} / {@code title:}) so a URL and a title can never hash to the same
 * key.
 */
@Component
public class NewsDeduplicationService {

    private final HashGenerator hashGenerator;

    public NewsDeduplicationService(HashGenerator hashGenerator) {
        this.hashGenerator = hashGenerator;
    }

    public String buildDeduplicationKey(String canonicalUrl, String sourceName, String normalizedTitle) {
        if (canonicalUrl != null && !canonicalUrl.isBlank()) {
            return hashGenerator.sha256Hex("url:" + canonicalUrl);
        }
        return hashGenerator.sha256Hex("title:" + safe(sourceName) + "|" + safe(normalizedTitle));
    }

    /**
     * Collapses items sharing a deduplication key, keeping the most recently
     * published one. This prevents a single batch from violating the unique
     * constraint against itself.
     */
    public List<NewsItem> collapseByKey(List<NewsItem> items) {
        Map<String, NewsItem> byKey = new LinkedHashMap<>();
        for (NewsItem item : items) {
            byKey.merge(item.getDeduplicationKey(), item, NewsDeduplicationService::preferMoreRecent);
        }
        return new ArrayList<>(byKey.values());
    }

    private static NewsItem preferMoreRecent(NewsItem existing, NewsItem candidate) {
        OffsetDateTime existingDate = existing.getPublishedAt();
        OffsetDateTime candidateDate = candidate.getPublishedAt();
        if (existingDate == null) {
            return candidate;
        }
        if (candidateDate == null) {
            return existing;
        }
        return candidateDate.isAfter(existingDate) ? candidate : existing;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
