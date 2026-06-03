package io.github.diegoalegil.animenewsaggregator.news.service;

import io.github.diegoalegil.animenewsaggregator.support.HashGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NewsNormalizerTest {

    private final NewsNormalizer normalizer = new NewsNormalizer(new HashGenerator());

    @Test
    void normalizesTitleCasingPunctuationAndWhitespace() {
        assertThat(normalizer.normalizeTitle("  Attack on Titan:  The   Final!! "))
                .isEqualTo("attack on titan the final");
    }

    @Test
    void normalizeTitleReturnsEmptyForNullOrBlank() {
        assertThat(normalizer.normalizeTitle(null)).isEmpty();
        assertThat(normalizer.normalizeTitle("   ")).isEmpty();
    }

    @Test
    void contentHashIsStableForSameContent() {
        assertThat(normalizer.contentHash("title", "summary"))
                .isEqualTo(normalizer.contentHash("title", "summary"));
    }

    @Test
    void contentHashChangesWhenTitleOrSummaryChanges() {
        String base = normalizer.contentHash("title", "summary");
        assertThat(normalizer.contentHash("title changed", "summary")).isNotEqualTo(base);
        assertThat(normalizer.contentHash("title", "summary changed")).isNotEqualTo(base);
    }

    @Test
    void contentHashSeparatorPreventsBoundaryCollision() {
        // With a naive space separator, ("a b","c") and ("a","b c") would both
        // hash "a b c"; the NUL separator keeps them distinct.
        assertThat(normalizer.contentHash("a b", "c")).isNotEqualTo(normalizer.contentHash("a", "b c"));
    }

    @Test
    void contentHashHandlesNullSummary() {
        assertThat(normalizer.contentHash("title", null))
                .isEqualTo(normalizer.contentHash("title", ""));
    }
}
