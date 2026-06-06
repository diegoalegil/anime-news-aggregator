package io.github.diegoalegil.animefeed.text;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlugGeneratorTest {

    @Test
    void lowercasesAndHyphenates() {
        assertThat(SlugGenerator.slugify("Hello, World!")).isEqualTo("hello-world");
    }

    @Test
    void transliteratesAccents() {
        assertThat(SlugGenerator.slugify("Café Olé")).isEqualTo("cafe-ole");
    }

    @Test
    void fallsBackForNonLatinTitles() {
        assertThat(SlugGenerator.slugify("進撃の巨人")).isEqualTo("untitled");
    }

    @Test
    void fallsBackForNullOrBlank() {
        assertThat(SlugGenerator.slugify(null)).isEqualTo("untitled");
        assertThat(SlugGenerator.slugify("   ")).isEqualTo("untitled");
    }

    @Test
    void trimsEdgeHyphens() {
        assertThat(SlugGenerator.slugify("  !!Wow!!  ")).isEqualTo("wow");
    }
}
