package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItem;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItemRepository;
import io.github.diegoalegil.animenewsaggregator.news.domain.NewsItemSpecifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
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
    private static final int MAX_PAGE_SIZE = 100;
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "publishedAt");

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

    @Transactional(readOnly = true)
    public Page<NewsItem> search(String source, OffsetDateTime from, OffsetDateTime to, String query, Pageable pageable) {
        int size = Math.min(pageable.getPageSize(), MAX_PAGE_SIZE);
        Pageable effective = PageRequest.of(pageable.getPageNumber(), size, NEWEST_FIRST);

        List<Specification<NewsItem>> filters = new ArrayList<>();
        String trimmedSource = blankToNull(source);
        if (trimmedSource != null) {
            filters.add(NewsItemSpecifications.hasSource(trimmedSource));
        }
        if (from != null) {
            filters.add(NewsItemSpecifications.publishedFrom(from));
        }
        if (to != null) {
            filters.add(NewsItemSpecifications.publishedTo(to));
        }
        String term = escapeLike(query);
        if (term != null) {
            filters.add(NewsItemSpecifications.titleContains(term.toLowerCase(Locale.ROOT)));
        }

        Specification<NewsItem> specification = filters.isEmpty() ? null : Specification.allOf(filters);
        return repository.findAll(specification, effective);
    }

    @Transactional(readOnly = true)
    public Optional<NewsItem> findById(UUID id) {
        return repository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<NewsItem> latest(int size) {
        int capped = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return repository.findAll(PageRequest.of(0, capped, NEWEST_FIRST)).getContent();
    }

    private static String escapeLike(String value) {
        String trimmed = blankToNull(value);
        if (trimmed == null) {
            return null;
        }
        return trimmed.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
