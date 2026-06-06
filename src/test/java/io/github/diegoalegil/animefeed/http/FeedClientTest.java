package io.github.diegoalegil.animefeed.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.diegoalegil.animefeed.FeedFetchException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exercises {@link FeedClient} against a local loopback HTTP server, so the test
 * does no real network I/O and never depends on external feeds.
 */
class FeedClientTest {

    private HttpServer server;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private FeedClient clientWithLimit(long maxBytes) {
        return new FeedClient(FeedHttpConfig.defaults().withMaxResponseBytes(maxBytes));
    }

    @Test
    void fetchesResponseBytes() {
        byte[] payload = "<rss>ok</rss>".getBytes(StandardCharsets.UTF_8);
        server.createContext("/feed", exchange -> respond(exchange, 200, payload, true));

        byte[] result = clientWithLimit(5_000_000).fetch(baseUrl + "/feed");

        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("<rss>ok</rss>");
    }

    @Test
    void followsRedirect() {
        byte[] payload = "<rss>redirected</rss>".getBytes(StandardCharsets.UTF_8);
        server.createContext("/feed", exchange -> respond(exchange, 200, payload, true));
        server.createContext("/redirect", exchange -> {
            exchange.getResponseHeaders().add("Location", baseUrl + "/feed");
            exchange.sendResponseHeaders(301, -1);
            exchange.close();
        });

        byte[] result = clientWithLimit(5_000_000).fetch(baseUrl + "/redirect");

        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("<rss>redirected</rss>");
    }

    @Test
    void rejectsResponseExceedingLimitWhileStreaming() {
        // Chunked response (no Content-Length) so the cap must be enforced while reading.
        server.createContext("/large", exchange -> respond(exchange, 200, new byte[2048], false));

        assertThatThrownBy(() -> clientWithLimit(1024).fetch(baseUrl + "/large"))
                .isInstanceOf(FeedFetchException.class)
                .hasMessageContaining("size limit");
    }

    @Test
    void wrapsHttpErrorStatus() {
        server.createContext("/error", exchange -> respond(exchange, 500, "boom".getBytes(StandardCharsets.UTF_8), true));

        assertThatThrownBy(() -> clientWithLimit(5_000_000).fetch(baseUrl + "/error"))
                .isInstanceOf(FeedFetchException.class)
                .hasMessageContaining("HTTP 500");
    }

    @Test
    void wrapsConnectionFailure() {
        int deadPort = server.getAddress().getPort();
        server.stop(0);
        server = null; // port is now free, so the connection is refused

        assertThatThrownBy(() -> clientWithLimit(5_000_000).fetch("http://127.0.0.1:" + deadPort + "/x"))
                .isInstanceOf(FeedFetchException.class);
    }

    private static void respond(HttpExchange exchange, int status, byte[] body, boolean fixedLength)
            throws IOException {
        exchange.sendResponseHeaders(status, fixedLength ? body.length : 0);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
