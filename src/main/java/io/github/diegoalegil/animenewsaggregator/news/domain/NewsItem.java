package io.github.diegoalegil.animenewsaggregator.news.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * A single, normalized and deduplicated news item.
 *
 * <p>{@code deduplicationKey} is the natural unique key and the sole uniqueness
 * authority; {@code canonicalUrl} is indexed but intentionally non-unique. Timestamps
 * are stored as {@code timestamptz} (mapped from {@link OffsetDateTime} in UTC).
 */
@Entity
@Table(
        name = "news_item",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_news_item_deduplication_key",
                columnNames = "deduplication_key"),
        indexes = {
                @Index(name = "idx_news_item_published_at", columnList = "published_at"),
                @Index(name = "idx_news_item_source_name", columnList = "source_name"),
                @Index(name = "idx_news_item_canonical_url", columnList = "canonical_url")
        })
public class NewsItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "title", columnDefinition = "text", nullable = false)
    private String title;

    @Column(name = "normalized_title", columnDefinition = "text", nullable = false)
    private String normalizedTitle;

    @Column(name = "slug", length = 255, nullable = false)
    private String slug;

    @Column(name = "summary", columnDefinition = "text")
    private String summary;

    @Column(name = "source_name", length = 200, nullable = false)
    private String sourceName;

    @Column(name = "source_url", columnDefinition = "text")
    private String sourceUrl;

    @Column(name = "original_url", columnDefinition = "text")
    private String originalUrl;

    @Column(name = "canonical_url", columnDefinition = "text")
    private String canonicalUrl;

    @Column(name = "image_url", columnDefinition = "text")
    private String imageUrl;

    @Column(name = "author", columnDefinition = "text")
    private String author;

    @Column(name = "published_at", nullable = false)
    private OffsetDateTime publishedAt;

    @Column(name = "fetched_at", nullable = false)
    private OffsetDateTime fetchedAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "external_id", columnDefinition = "text")
    private String externalId;

    @Column(name = "content_hash", length = 64, nullable = false)
    private String contentHash;

    @Column(name = "deduplication_key", length = 64, nullable = false)
    private String deduplicationKey;

    @Column(name = "language", length = 20)
    private String language;

    protected NewsItem() {
        // Required by JPA.
    }

    private NewsItem(Builder builder) {
        this.title = builder.title;
        this.normalizedTitle = builder.normalizedTitle;
        this.slug = builder.slug;
        this.summary = builder.summary;
        this.sourceName = builder.sourceName;
        this.sourceUrl = builder.sourceUrl;
        this.originalUrl = builder.originalUrl;
        this.canonicalUrl = builder.canonicalUrl;
        this.imageUrl = builder.imageUrl;
        this.author = builder.author;
        this.publishedAt = builder.publishedAt;
        this.fetchedAt = builder.fetchedAt;
        this.updatedAt = builder.updatedAt;
        this.externalId = builder.externalId;
        this.contentHash = builder.contentHash;
        this.deduplicationKey = builder.deduplicationKey;
        this.language = builder.language;
    }

    /**
     * Copies the mutable, content-derived fields from a freshly fetched item and
     * bumps {@code updatedAt}. {@code publishedAt}, {@code fetchedAt} and the
     * identity fields are intentionally left untouched.
     */
    public void applyUpdate(NewsItem incoming) {
        this.title = incoming.title;
        this.normalizedTitle = incoming.normalizedTitle;
        this.slug = incoming.slug;
        this.summary = incoming.summary;
        this.imageUrl = incoming.imageUrl;
        this.author = incoming.author;
        this.externalId = incoming.externalId;
        this.language = incoming.language;
        this.contentHash = incoming.contentHash;
        this.updatedAt = incoming.fetchedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getNormalizedTitle() {
        return normalizedTitle;
    }

    public String getSlug() {
        return slug;
    }

    public String getSummary() {
        return summary;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getCanonicalUrl() {
        return canonicalUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getAuthor() {
        return author;
    }

    public OffsetDateTime getPublishedAt() {
        return publishedAt;
    }

    public OffsetDateTime getFetchedAt() {
        return fetchedAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getExternalId() {
        return externalId;
    }

    public String getContentHash() {
        return contentHash;
    }

    public String getDeduplicationKey() {
        return deduplicationKey;
    }

    public String getLanguage() {
        return language;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NewsItem other)) {
            return false;
        }
        return deduplicationKey != null && deduplicationKey.equals(other.deduplicationKey);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(deduplicationKey);
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for creating new {@link NewsItem} instances.
     */
    public static final class Builder {

        private String title;
        private String normalizedTitle;
        private String slug;
        private String summary;
        private String sourceName;
        private String sourceUrl;
        private String originalUrl;
        private String canonicalUrl;
        private String imageUrl;
        private String author;
        private OffsetDateTime publishedAt;
        private OffsetDateTime fetchedAt;
        private OffsetDateTime updatedAt;
        private String externalId;
        private String contentHash;
        private String deduplicationKey;
        private String language;

        private Builder() {
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder normalizedTitle(String normalizedTitle) {
            this.normalizedTitle = normalizedTitle;
            return this;
        }

        public Builder slug(String slug) {
            this.slug = slug;
            return this;
        }

        public Builder summary(String summary) {
            this.summary = summary;
            return this;
        }

        public Builder sourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        public Builder sourceUrl(String sourceUrl) {
            this.sourceUrl = sourceUrl;
            return this;
        }

        public Builder originalUrl(String originalUrl) {
            this.originalUrl = originalUrl;
            return this;
        }

        public Builder canonicalUrl(String canonicalUrl) {
            this.canonicalUrl = canonicalUrl;
            return this;
        }

        public Builder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder publishedAt(OffsetDateTime publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        public Builder fetchedAt(OffsetDateTime fetchedAt) {
            this.fetchedAt = fetchedAt;
            return this;
        }

        public Builder updatedAt(OffsetDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Builder externalId(String externalId) {
            this.externalId = externalId;
            return this;
        }

        public Builder contentHash(String contentHash) {
            this.contentHash = contentHash;
            return this;
        }

        public Builder deduplicationKey(String deduplicationKey) {
            this.deduplicationKey = deduplicationKey;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public NewsItem build() {
            return new NewsItem(this);
        }
    }
}
