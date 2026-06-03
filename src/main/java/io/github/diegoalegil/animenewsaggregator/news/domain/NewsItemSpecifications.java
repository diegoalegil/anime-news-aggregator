package io.github.diegoalegil.animenewsaggregator.news.domain;

import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;

/**
 * Reusable {@link Specification}s for the news search filters. Building predicates
 * only for the filters that are present avoids the "is null parameter" typing
 * problem that plagues optional filters expressed in JPQL.
 */
public final class NewsItemSpecifications {

    private static final char ESCAPE = '\\';

    private NewsItemSpecifications() {
    }

    public static Specification<NewsItem> hasSource(String source) {
        return (root, query, cb) -> cb.equal(root.<String>get("sourceName"), source);
    }

    public static Specification<NewsItem> publishedFrom(OffsetDateTime from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<OffsetDateTime>get("publishedAt"), from);
    }

    public static Specification<NewsItem> publishedTo(OffsetDateTime to) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.<OffsetDateTime>get("publishedAt"), to);
    }

    /**
     * Case-insensitive title substring match. The term must already have its LIKE
     * wildcards escaped and be lowercased.
     */
    public static Specification<NewsItem> titleContains(String escapedLowercaseTerm) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.<String>get("title")), "%" + escapedLowercaseTerm + "%", ESCAPE);
    }
}
