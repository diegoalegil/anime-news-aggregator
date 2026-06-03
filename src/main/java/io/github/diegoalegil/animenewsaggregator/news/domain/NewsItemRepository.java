package io.github.diegoalegil.animenewsaggregator.news.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link NewsItem}. Includes a bulk lookup by deduplication key so
 * the upsert path can pre-load existing rows in a single query (avoiding N+1), and
 * a filtered search for the API.
 */
public interface NewsItemRepository extends JpaRepository<NewsItem, UUID> {

    List<NewsItem> findAllByDeduplicationKeyIn(Collection<String> deduplicationKeys);

    Optional<NewsItem> findByDeduplicationKey(String deduplicationKey);

    /**
     * Filtered search. Each filter is optional (null means "no filter"); the title
     * filter is a case-insensitive substring match with LIKE wildcards escaped by
     * the caller.
     */
    @Query("""
            select n from NewsItem n
            where (:source is null or n.sourceName = :source)
              and (:from is null or n.publishedAt >= :from)
              and (:to is null or n.publishedAt <= :to)
              and (:query is null or lower(n.title) like lower(concat('%', :query, '%')) escape '\\')
            """)
    Page<NewsItem> search(@Param("source") String source,
                          @Param("from") OffsetDateTime from,
                          @Param("to") OffsetDateTime to,
                          @Param("query") String query,
                          Pageable pageable);
}
