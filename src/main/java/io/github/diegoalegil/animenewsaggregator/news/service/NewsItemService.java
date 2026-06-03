package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Persists batches of news items idempotently.
 *
 * <p>The batch is first collapsed by deduplication key, then existing rows are
 * loaded in a single query (avoiding N+1). New items are inserted; existing items
 * are updated only when their content hash changed; otherwise they are left
 * untouched. The unique constraint on {@code deduplication_key} is the database
 * level guard, and the aggregation job isolates failures per source.
 */
@Service
public class NewsItemService {

    private static final Logger log = LoggerFactory.getLogger(NewsItemService.class);

    private final NewsItemRepository repository;
    private final NewsDeduplicationService deduplicationService;

    public NewsItemService(NewsItemRepository repository, NewsDeduplicationService deduplicationService) {
        this.repository = repository;
        this.deduplicationService = deduplicationService;
    }

    @Transactional
    public UpsertResult upsertAll(List<NewsItem> candidates) {
        List<NewsItem> batch = deduplicationService.collapseByKey(candidates);
        if (batch.isEmpty()) {
            return UpsertResult.empty();
        }

        Set<String> keys = batch.stream().map(NewsItem::getDeduplicationKey).collect(Collectors.toSet());
        Map<String, NewsItem> existingByKey = repository.findAllByDeduplicationKeyIn(keys).stream()
                .collect(Collectors.toMap(NewsItem::getDeduplicationKey, Function.identity()));

        List<NewsItem> toSave = new ArrayList<>();
        int inserted = 0;
        int updated = 0;
        int unchanged = 0;
        for (NewsItem candidate : batch) {
            NewsItem stored = existingByKey.get(candidate.getDeduplicationKey());
            if (stored == null) {
                toSave.add(candidate);
                inserted++;
            } else if (!stored.getContentHash().equals(candidate.getContentHash())) {
                stored.applyUpdate(candidate);
                toSave.add(stored);
                updated++;
            } else {
                unchanged++;
            }
        }

        repository.saveAll(toSave);
        log.debug("Upsert batch: {} inserted, {} updated, {} unchanged", inserted, updated, unchanged);
        return new UpsertResult(inserted, updated, unchanged);
    }
}
