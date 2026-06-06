package io.github.diegoalegil.animefeed.model;

import java.time.OffsetDateTime;

/**
 * A raw item extracted from a feed, before normalization and deduplication.
 *
 * <p>Every field except a usable identifier may be absent depending on the
 * source, so consumers must treat all fields as nullable. To obtain the derived,
 * deduplication-ready form use
 * {@link io.github.diegoalegil.animefeed.FeedIngestor} which maps each
 * {@code FeedItem} to a {@link NormalizedItem}.
 *
 * @param title       the item title, or {@code null}
 * @param link        the article URL, or {@code null}
 * @param guid        the feed-provided identifier (RSS {@code guid} / Atom {@code id}), or {@code null}
 * @param summary     the description or content (may contain HTML), or {@code null}
 * @param author      the author, or {@code null}
 * @param imageUrl    a representative image URL, or {@code null}
 * @param publishedAt the publish date, or {@code null} if absent or unparseable
 */
public record FeedItem(
        String title,
        String link,
        String guid,
        String summary,
        String author,
        String imageUrl,
        OffsetDateTime publishedAt) {

    /**
     * Returns a new builder for assembling a {@code FeedItem}.
     *
     * @return a fresh builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link FeedItem}. Not thread-safe; use one per item.
     */
    public static final class Builder {

        private String title;
        private String link;
        private String guid;
        private String summary;
        private String author;
        private String imageUrl;
        private OffsetDateTime publishedAt;

        private Builder() {
        }

        /** @param title the item title @return this builder */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /** @param link the article URL @return this builder */
        public Builder link(String link) {
            this.link = link;
            return this;
        }

        /** @param guid the feed-provided identifier @return this builder */
        public Builder guid(String guid) {
            this.guid = guid;
            return this;
        }

        /** @param summary the description or content @return this builder */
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

        /** @param publishedAt the publish date @return this builder */
        public Builder publishedAt(OffsetDateTime publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        /** @return the assembled immutable {@link FeedItem} */
        public FeedItem build() {
            return new FeedItem(title, link, guid, summary, author, imageUrl, publishedAt);
        }
    }
}
