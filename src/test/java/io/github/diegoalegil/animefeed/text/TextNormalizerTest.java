package io.github.diegoalegil.animefeed.text;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextNormalizerTest {

    @Test
    void normalizesTitle() {
        assertThat(TextNormalizer.normalizeTitle("  Hello,  WORLD!! ")).isEqualTo("hello world");
    }

    @Test
    void emptyTitleForNullOrBlank() {
        assertThat(TextNormalizer.normalizeTitle(null)).isEmpty();
        assertThat(TextNormalizer.normalizeTitle("   ")).isEmpty();
    }

    @Test
    void contentHashChangesWithContent() {
        assertThat(TextNormalizer.contentHash("a", "b"))
                .isNotEqualTo(TextNormalizer.contentHash("a", "c"));
    }

    @Test
    void contentHashNulSeparatorPreventsBoundaryCollision() {
        assertThat(TextNormalizer.contentHash("a b", "c"))
                .isNotEqualTo(TextNormalizer.contentHash("a", "b c"));
    }

    @Test
    void contentHashIsStable() {
        assertThat(TextNormalizer.contentHash("title", "summary"))
                .isEqualTo(TextNormalizer.contentHash("title", "summary"))
                .hasSize(64);
    }
}
