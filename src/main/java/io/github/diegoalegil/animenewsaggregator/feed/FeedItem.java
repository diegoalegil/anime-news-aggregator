package io.github.diegoalegil.animenewsaggregator.feed;

import java.time.OffsetDateTime;

/**
 * A raw item extracted from a feed, before normalization and deduplication.
 * Every field except a usable identifier may be absent depending on the source,
 * so consumers must treat all fields as nullable.
 */
public record FeedItem(
        String title,
        String link,
        String guid,
        String summary,
        String author,
        String imageUrl,
        OffsetDateTime publishedAt) {

    public static Builder builder() {
        return new Builder();
    }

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

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder link(String link) {
            this.link = link;
            return this;
        }

        public Builder guid(String guid) {
            this.guid = guid;
            return this;
        }

        public Builder summary(String summary) {
            this.summary = summary;
            return this;
        }

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        public Builder publishedAt(OffsetDateTime publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        public FeedItem build() {
            return new FeedItem(title, link, guid, summary, author, imageUrl, publishedAt);
        }
    }
}
