package io.github.diegoalegil.animenewsaggregator.support;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlugGeneratorTest {

    private final SlugGenerator slugGenerator = new SlugGenerator();

    @Test
    void slugifiesPlainTitle() {
        assertThat(slugGenerator.slugify("Attack on Titan Final Season")).isEqualTo("attack-on-titan-final-season");
    }

    @Test
    void transliteratesAccents() {
        assertThat(slugGenerator.slugify("Café Crème")).isEqualTo("cafe-creme");
    }

    @Test
    void collapsesAndTrimsSeparators() {
        assertThat(slugGenerator.slugify("  Hello --- World!!  ")).isEqualTo("hello-world");
    }

    @Test
    void fallsBackForNullOrBlank() {
        assertThat(slugGenerator.slugify(null)).isEqualTo("untitled");
        assertThat(slugGenerator.slugify("   ")).isEqualTo("untitled");
    }

    @Test
    void fallsBackForTitlesWithoutLatinCharacters() {
        assertThat(slugGenerator.slugify("進撃の巨人")).isEqualTo("untitled");
    }

    @Test
    void truncatesLongTitlesWithoutTrailingHyphen() {
        String longTitle = "word ".repeat(100);
        String slug = slugGenerator.slugify(longTitle);
        assertThat(slug.length()).isLessThanOrEqualTo(200);
        assertThat(slug).doesNotEndWith("-");
    }
}
