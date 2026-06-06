package io.github.diegoalegil.animefeed.text;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class UrlNormalizerTest {

    @Test
    void lowercasesHostDropsDefaultPortFragmentAndTrackingParamsAndSorts() {
        Optional<String> result =
                UrlNormalizer.normalize("https://Example.com:443/Path/?utm_source=x&b=2&a=1#frag");

        assertThat(result).contains("https://example.com/Path?a=1&b=2");
    }

    @Test
    void isIdempotent() {
        String once = UrlNormalizer.normalize("https://Example.com/a/?utm_medium=x&z=1").orElseThrow();
        String twice = UrlNormalizer.normalize(once).orElseThrow();
        assertThat(twice).isEqualTo(once);
    }

    @Test
    void emptyForNullOrBlank() {
        assertThat(UrlNormalizer.normalize(null)).isEmpty();
        assertThat(UrlNormalizer.normalize("   ")).isEmpty();
    }

    @Test
    void returnsTrimmedInputWhenNotAUrl() {
        assertThat(UrlNormalizer.normalize("  not a url  ")).contains("not a url");
    }
}
