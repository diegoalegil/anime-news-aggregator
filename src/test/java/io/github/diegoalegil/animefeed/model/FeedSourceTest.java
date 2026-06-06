package io.github.diegoalegil.animefeed.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeedSourceTest {

    @Test
    void acceptsValidNameAndUrl() {
        FeedSource source = new FeedSource("Anime News Network", "https://www.animenewsnetwork.com/rss.xml");
        assertThat(source.name()).isEqualTo("Anime News Network");
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> new FeedSource("  ", "https://x"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name");
    }

    @Test
    void rejectsBlankUrl() {
        assertThatThrownBy(() -> new FeedSource("ANN", " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("url");
    }
}
