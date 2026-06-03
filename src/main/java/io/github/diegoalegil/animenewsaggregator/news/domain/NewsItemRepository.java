package io.github.diegoalegil.animenewsaggregator.news.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link NewsItem}. Includes a bulk lookup by deduplication key so
 * the upsert path can pre-load existing rows in a single query (avoiding N+1), and
 * specification support for the API's optional filters.
 */
public interface NewsItemRepository extends JpaRepository<NewsItem, UUID>, JpaSpecificationExecutor<NewsItem> {

    List<NewsItem> findAllByDeduplicationKeyIn(Collection<String> deduplicationKeys);

    Optional<NewsItem> findByDeduplicationKey(String deduplicationKey);
}
