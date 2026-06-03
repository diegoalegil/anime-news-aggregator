package io.github.diegoalegil.animenewsaggregator.feed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

/**
 * Fetches raw feed bytes over HTTP. Connect and read timeouts come from the
 * auto-configured {@link RestClient.Builder} ({@code spring.http.client.*}). The
 * response body is read with a hard size cap <em>while streaming</em>, so an
 * oversized feed is rejected before it is buffered or parsed.
 */
@Component
public class FeedClient {

    private static final Logger log = LoggerFactory.getLogger(FeedClient.class);
    private static final String ACCEPT =
            "application/rss+xml, application/atom+xml, application/xml;q=0.9, text/xml;q=0.8, */*;q=0.5";
    private static final String USER_AGENT = "anime-news-aggregator/0.0.1";

    private final RestClient restClient;
    private final long maxResponseBytes;

    public FeedClient(RestClient.Builder restClientBuilder,
                      @Value("${anime-news.http.max-response-bytes:5242880}") long maxResponseBytes) {
        this.restClient = restClientBuilder.build();
        this.maxResponseBytes = maxResponseBytes;
    }

    public byte[] fetch(String url) {
        URI uri = URI.create(url);
        try {
            return restClient.get()
                    .uri(uri)
                    .header("Accept", ACCEPT)
                    .header("User-Agent", USER_AGENT)
                    .exchange((request, response) -> {
                        HttpStatusCode status = response.getStatusCode();
                        if (status.isError()) {
                            throw new FeedFetchException(
                                    "Feed request to " + url + " returned HTTP " + status.value());
                        }
                        long declaredLength = response.getHeaders().getContentLength();
                        if (declaredLength > maxResponseBytes) {
                            throw new FeedFetchException("Feed at " + url + " declares " + declaredLength
                                    + " bytes, exceeding the limit of " + maxResponseBytes);
                        }
                        try (InputStream body = response.getBody()) {
                            return readBounded(body, url);
                        }
                    });
        } catch (FeedFetchException e) {
            throw e;
        } catch (Exception e) {
            if (e.getCause() instanceof FeedFetchException cause) {
                throw cause;
            }
            throw new FeedFetchException("Failed to fetch feed: " + url, e);
        }
    }

    private byte[] readBounded(InputStream input, String url) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        long total = 0;
        int read;
        while ((read = input.read(chunk)) != -1) {
            total += read;
            if (total > maxResponseBytes) {
                throw new FeedFetchException(
                        "Feed at " + url + " exceeds the size limit of " + maxResponseBytes + " bytes");
            }
            buffer.write(chunk, 0, read);
        }
        log.debug("Fetched {} bytes from {}", total, url);
        return buffer.toByteArray();
    }
}
