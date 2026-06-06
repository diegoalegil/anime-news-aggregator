package io.github.diegoalegil.animefeed.text;

import io.github.diegoalegil.animefeed.model.NormalizedItem;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds deduplication keys and collapses duplicates within a single batch.
 *
 * <p>The key is the canonical URL when available, otherwise a fallback built from
 * the source name and normalized title. The key type is encoded as a prefix
 * ({@code url:} / {@code title:}) so a URL and a title can never hash to the same
 * key.
 */
public final class DeduplicationKeyBuilder {

    private DeduplicationKeyBuilder() {
    }

    /**
     * Builds a stable deduplication key.
     *
     * @param canonicalUrl   the canonicalized article URL, or {@code null}/blank
     * @param sourceName     the source name (used only for the title fallback)
     * @param normalizedTitle the normalized title (used only for the fallback)
     * @return a SHA-256 hex key; URL-based when a canonical URL is present,
     *         otherwise title-based
     */
    public static String build(String canonicalUrl, String sourceName, String normalizedTitle) {
        if (canonicalUrl != null && !canonicalUrl.isBlank()) {
            return HashGenerator.sha256Hex("url:" + canonicalUrl);
        }
        return HashGenerator.sha256Hex("title:" + safe(sourceName) + "|" + safe(normalizedTitle));
    }

    /**
     * Collapses items sharing a deduplication key, keeping the most recently
     * published one. This prevents a single batch from containing two entries
     * that would later collide on the same key.
     *
     * @param items the items to collapse (insertion order is otherwise preserved)
     * @return a new list with at most one item per deduplication key
     */
    public static List<NormalizedItem> collapseByKey(List<NormalizedItem> items) {
        Map<String, NormalizedItem> byKey = new LinkedHashMap<>();
        for (NormalizedItem item : items) {
            byKey.merge(item.deduplicationKey(), item, DeduplicationKeyBuilder::preferMoreRecent);
        }
        return new ArrayList<>(byKey.values());
    }

    private static NormalizedItem preferMoreRecent(NormalizedItem existing, NormalizedItem candidate) {
        OffsetDateTime existingDate = existing.publishedAt();
        OffsetDateTime candidateDate = candidate.publishedAt();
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
