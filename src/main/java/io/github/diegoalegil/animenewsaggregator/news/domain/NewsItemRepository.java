package io.github.diegoalegil.animenewsaggregator.news.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link NewsItem}. Includes a bulk lookup by deduplication key so
 * the upsert path can pre-load existing rows in a single query (avoiding N+1).
 */
public interface NewsItemRepository extends JpaRepository<NewsItem, UUID> {

    List<NewsItem> findAllByDeduplicationKeyIn(Collection<String> deduplicationKeys);

    Optional<NewsItem> findByDeduplicationKey(String deduplicationKey);
}
