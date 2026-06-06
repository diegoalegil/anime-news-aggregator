package io.github.diegoalegil.animefeed.http;

import io.github.diegoalegil.animefeed.FeedFetchException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.OptionalLong;

/**
 * Fetches raw feed bytes over HTTP using the JDK {@link HttpClient}.
 *
 * <p>Redirects are followed ({@link HttpClient.Redirect#NORMAL}), which several
 * anime feeds rely on (for example Anime News Network and FeedBurner answer with
 * a 301). The response body is read with a hard size cap <em>while streaming</em>,
 * so an oversized feed is rejected before it is fully buffered or parsed.
 *
 * <p>Instances are immutable and thread-safe; a single client can be shared.
 */
public final class FeedClient {

    private static final Logger LOG = System.getLogger(FeedClient.class.getName());

    private final HttpClient httpClient;
    private final FeedHttpConfig config;

    /**
     * Creates a client with {@link FeedHttpConfig#defaults()}.
     */
    public FeedClient() {
        this(FeedHttpConfig.defaults());
    }

    /**
     * Creates a client with the given configuration.
     *
     * @param config the HTTP settings to use
     */
    public FeedClient(FeedHttpConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.connectTimeout())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Fetches the bytes of the feed at {@code url}.
     *
     * @param url the absolute feed URL
     * @return the response body bytes
     * @throws FeedFetchException on a network failure, a non-success status, or a
     *                            response exceeding the configured size limit
     */
    public byte[] fetch(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(config.requestTimeout())
                .header("Accept", config.acceptHeader())
                .header("User-Agent", config.userAgent())
                .GET()
                .build();
        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            int status = response.statusCode();
            if (status >= 400) {
                response.body().close();
                throw new FeedFetchException("Feed request to " + url + " returned HTTP " + status);
            }
            OptionalLong declaredLength = response.headers().firstValueAsLong("Content-Length");
            if (declaredLength.isPresent() && declaredLength.getAsLong() > config.maxResponseBytes()) {
                response.body().close();
                throw new FeedFetchException("Feed at " + url + " declares " + declaredLength.getAsLong()
                        + " bytes, exceeding the limit of " + config.maxResponseBytes());
            }
            try (InputStream body = response.body()) {
                return readBounded(body, url);
            }
        } catch (FeedFetchException e) {
            throw e;
        } catch (IOException e) {
            throw new FeedFetchException("Failed to fetch feed: " + url, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FeedFetchException("Interrupted while fetching feed: " + url, e);
        }
    }

    private byte[] readBounded(InputStream input, String url) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        long total = 0;
        int read;
        while ((read = input.read(chunk)) != -1) {
            total += read;
            if (total > config.maxResponseBytes()) {
                throw new FeedFetchException(
                        "Feed at " + url + " exceeds the size limit of " + config.maxResponseBytes() + " bytes");
            }
            buffer.write(chunk, 0, read);
        }
        long fetched = total;
        LOG.log(Level.DEBUG, () -> "Fetched " + fetched + " bytes from " + url);
        return buffer.toByteArray();
    }
}
