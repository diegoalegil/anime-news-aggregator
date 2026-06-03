package io.github.diegoalegil.animenewsaggregator.support;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class UrlNormalizerTest {

    private final UrlNormalizer normalizer = new UrlNormalizer();

    @Test
    void returnsEmptyForNullOrBlank() {
        assertThat(normalizer.normalize(null)).isEmpty();
        assertThat(normalizer.normalize("   ")).isEmpty();
    }

    @Test
    void lowercasesHostAndScheme() {
        assertThat(normalizer.normalize("HTTPS://WWW.Example.COM/News"))
                .contains("https://www.example.com/News");
    }

    @Test
    void removesFragment() {
        assertThat(normalizer.normalize("https://example.com/a#section"))
                .contains("https://example.com/a");
    }

    @Test
    void removesTrailingSlashAndDefaultPort() {
        assertThat(normalizer.normalize("https://example.com:443/news/"))
                .contains("https://example.com/news");
        assertThat(normalizer.normalize("http://example.com:80/"))
                .contains("http://example.com");
    }

    @Test
    void stripsTrackingParametersButKeepsOthers() {
        assertThat(normalizer.normalize("https://example.com/a?utm_source=x&id=42&fbclid=abc"))
                .contains("https://example.com/a?id=42");
    }

    @Test
    void sortsRemainingQueryParametersForStability() {
        assertThat(normalizer.normalize("https://example.com/a?b=2&a=1"))
                .contains("https://example.com/a?a=1&b=2");
    }

    @Test
    void dropsQueryWhenOnlyTrackingParametersRemain() {
        assertThat(normalizer.normalize("https://example.com/a?utm_source=x&utm_medium=y"))
                .contains("https://example.com/a");
    }

    @Test
    void isIdempotent() {
        String once = normalizer.normalize("HTTPS://Example.com:443/News/?b=2&a=1&utm_source=z#top").orElseThrow();
        Optional<String> twice = normalizer.normalize(once);
        assertThat(twice).contains(once);
    }

    @Test
    void returnsBestEffortForUnparseableInput() {
        assertThat(normalizer.normalize("not a url")).contains("not a url");
    }
}
