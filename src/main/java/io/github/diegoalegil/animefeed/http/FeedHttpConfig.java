package io.github.diegoalegil.animefeed.http;

import java.time.Duration;

/**
 * Immutable HTTP settings for {@link FeedClient}.
 *
 * <p>Obtain a baseline with {@link #defaults()} and derive variants with the
 * {@code withX} methods, for example
 * {@code FeedHttpConfig.defaults().withRequestTimeout(Duration.ofSeconds(20))}.
 *
 * @param connectTimeout   TCP connect timeout
 * @param requestTimeout   overall request timeout
 * @param maxResponseBytes hard cap on the response body size, enforced while streaming
 * @param userAgent        the {@code User-Agent} header sent with each request
 * @param acceptHeader     the {@code Accept} header sent with each request
 */
public record FeedHttpConfig(
        Duration connectTimeout,
        Duration requestTimeout,
        long maxResponseBytes,
        String userAgent,
        String acceptHeader) {

    private static final String DEFAULT_USER_AGENT = "anime-feed-parser (+https://github.com/diegoalegil/anime-feed-parser)";
    private static final String DEFAULT_ACCEPT =
            "application/rss+xml, application/atom+xml, application/xml;q=0.9, text/xml;q=0.8, */*;q=0.5";

    /**
     * Validates the settings.
     *
     * @throws IllegalArgumentException if a timeout is null/non-positive, the size
     *                                  cap is not positive, or a header is blank
     */
    public FeedHttpConfig {
        if (connectTimeout == null || connectTimeout.isNegative() || connectTimeout.isZero()) {
            throw new IllegalArgumentException("connectTimeout must be positive");
        }
        if (requestTimeout == null || requestTimeout.isNegative() || requestTimeout.isZero()) {
            throw new IllegalArgumentException("requestTimeout must be positive");
        }
        if (maxResponseBytes <= 0) {
            throw new IllegalArgumentException("maxResponseBytes must be positive");
        }
        if (userAgent == null || userAgent.isBlank()) {
            throw new IllegalArgumentException("userAgent must not be blank");
        }
        if (acceptHeader == null || acceptHeader.isBlank()) {
            throw new IllegalArgumentException("acceptHeader must not be blank");
        }
    }

    /**
     * Returns sensible defaults: 10s connect, 30s request, 5 MiB cap, a library
     * {@code User-Agent} and a feed-oriented {@code Accept} header.
     *
     * @return the default configuration
     */
    public static FeedHttpConfig defaults() {
        return new FeedHttpConfig(
                Duration.ofSeconds(10),
                Duration.ofSeconds(30),
                5_242_880L,
                DEFAULT_USER_AGENT,
                DEFAULT_ACCEPT);
    }

    /** @param connectTimeout the new connect timeout @return a copy with that timeout */
    public FeedHttpConfig withConnectTimeout(Duration connectTimeout) {
        return new FeedHttpConfig(connectTimeout, requestTimeout, maxResponseBytes, userAgent, acceptHeader);
    }

    /** @param requestTimeout the new request timeout @return a copy with that timeout */
    public FeedHttpConfig withRequestTimeout(Duration requestTimeout) {
        return new FeedHttpConfig(connectTimeout, requestTimeout, maxResponseBytes, userAgent, acceptHeader);
    }

    /** @param maxResponseBytes the new size cap @return a copy with that cap */
    public FeedHttpConfig withMaxResponseBytes(long maxResponseBytes) {
        return new FeedHttpConfig(connectTimeout, requestTimeout, maxResponseBytes, userAgent, acceptHeader);
    }

    /** @param userAgent the new User-Agent @return a copy with that User-Agent */
    public FeedHttpConfig withUserAgent(String userAgent) {
        return new FeedHttpConfig(connectTimeout, requestTimeout, maxResponseBytes, userAgent, acceptHeader);
    }

    /** @param acceptHeader the new Accept header @return a copy with that Accept header */
    public FeedHttpConfig withAcceptHeader(String acceptHeader) {
        return new FeedHttpConfig(connectTimeout, requestTimeout, maxResponseBytes, userAgent, acceptHeader);
    }
}
