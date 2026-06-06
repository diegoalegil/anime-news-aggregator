package io.github.diegoalegil.animefeed.model;

import java.time.OffsetDateTime;

/**
 * A feed item after normalization and deduplication-key derivation, ready to be
 * stored or compared by a consumer.
 *
 * <p>Editorial concerns (language, publication status, translations) are
 * deliberately absent: this library normalizes and deduplicates, it does not
 * decide what to publish. {@code title} is never blank ({@code "Untitled"} is
 * used as a last resort); {@code normalizedTitle}, {@code slug},
 * {@code contentHash} and {@code deduplicationKey} are always present;
 * {@code publishedAt} and {@code fetchedAt} are always present
 * ({@code publishedAt} falls back to {@code fetchedAt} when the feed omits it).
 * Remaining fields may be {@code null}.
 *
 * @param title           the display title (never blank)
 * @param normalizedTitle the title normalized for matching (lowercased, depunctuated)
 * @param slug            a URL-friendly slug derived from the title (non-unique)
 * @param summary         the description/content (may contain HTML), or {@code null}
 * @param author          the author, or {@code null}
 * @param imageUrl        a representative image URL, or {@code null}
 * @param sourceName      the configured source name
 * @param sourceUrl       the configured feed URL the item came from
 * @param originalUrl     the article URL exactly as published, or {@code null}
 * @param canonicalUrl    the canonicalized {@code originalUrl} (tracking params dropped, etc.), or {@code null}
 * @param externalId      the feed-provided identifier (guid/id), or {@code null}
 * @param contentHash     a stable SHA-256 hex of the normalized title and summary
 * @param deduplicationKey a stable key identifying the item across feeds and runs
 * @param publishedAt     the publish date (falls back to {@code fetchedAt})
 * @param fetchedAt       when the item was fetched
 */
public record NormalizedItem(
        String title,
        String normalizedTitle,
        String slug,
        String summary,
        String author,
        String imageUrl,
        String sourceName,
        String sourceUrl,
        String originalUrl,
        String canonicalUrl,
        String externalId,
        String contentHash,
        String deduplicationKey,
        OffsetDateTime publishedAt,
        OffsetDateTime fetchedAt) {

    /**
     * Returns a new builder for assembling a {@code NormalizedItem}.
     *
     * @return a fresh builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link NormalizedItem}. Not thread-safe; use one per item.
     */
    public static final class Builder {

        private String title;
        private String normalizedTitle;
        private String slug;
        private String summary;
        private String author;
        private String imageUrl;
        private String sourceName;
        private String sourceUrl;
        private String originalUrl;
        private String canonicalUrl;
        private String externalId;
        private String contentHash;
        private String deduplicationKey;
        private OffsetDateTime publishedAt;
        private OffsetDateTime fetchedAt;

        private Builder() {
        }

        /** @param title the display title @return this builder */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /** @param normalizedTitle the normalized title @return this builder */
        public Builder normalizedTitle(String normalizedTitle) {
            this.normalizedTitle = normalizedTitle;
            return this;
        }

        /** @param slug the slug @return this builder */
        public Builder slug(String slug) {
            this.slug = slug;
            return this;
        }

        /** @param summary the description/content @return this builder */
        public Builder summary(String summary) {
            this.summary = summary;
            return this;
        }

        /** @param author the author @return this builder */
        public Builder author(String author) {
            this.author = author;
            return this;
        }

        /** @param imageUrl a representative image URL @return this builder */
        public Builder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        /** @param sourceName the source name @return this builder */
        public Builder sourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        /** @param sourceUrl the feed URL @return this builder */
        public Builder sourceUrl(String sourceUrl) {
            this.sourceUrl = sourceUrl;
            return this;
        }

        /** @param originalUrl the article URL as published @return this builder */
        public Builder originalUrl(String originalUrl) {
            this.originalUrl = originalUrl;
            return this;
        }

        /** @param canonicalUrl the canonicalized URL @return this builder */
        public Builder canonicalUrl(String canonicalUrl) {
            this.canonicalUrl = canonicalUrl;
            return this;
        }

        /** @param externalId the feed-provided identifier @return this builder */
        public Builder externalId(String externalId) {
            this.externalId = externalId;
            return this;
        }

        /** @param contentHash the content hash @return this builder */
        public Builder contentHash(String contentHash) {
            this.contentHash = contentHash;
            return this;
        }

        /** @param deduplicationKey the deduplication key @return this builder */
        public Builder deduplicationKey(String deduplicationKey) {
            this.deduplicationKey = deduplicationKey;
            return this;
        }

        /** @param publishedAt the publish date @return this builder */
        public Builder publishedAt(OffsetDateTime publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        /** @param fetchedAt the fetch time @return this builder */
        public Builder fetchedAt(OffsetDateTime fetchedAt) {
            this.fetchedAt = fetchedAt;
            return this;
        }

        /** @return the assembled immutable {@link NormalizedItem} */
        public NormalizedItem build() {
            return new NormalizedItem(title, normalizedTitle, slug, summary, author, imageUrl,
                    sourceName, sourceUrl, originalUrl, canonicalUrl, externalId, contentHash,
                    deduplicationKey, publishedAt, fetchedAt);
        }
    }
}
