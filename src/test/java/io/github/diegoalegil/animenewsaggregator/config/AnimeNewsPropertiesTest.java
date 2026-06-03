package io.github.diegoalegil.animenewsaggregator.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class AnimeNewsPropertiesTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfig.class);

    @Test
    void bindsSourcesAndAppliesDefaults() {
        runner.withPropertyValues(
                "anime-news.sources[0].name=Anime News Network",
                "anime-news.sources[0].url=https://example.com/rss",
                "anime-news.sources[1].name=MyAnimeList",
                "anime-news.sources[1].url=https://example.net/rss"
        ).run(context -> {
            assertThat(context).hasNotFailed();
            AnimeNewsProperties properties = context.getBean(AnimeNewsProperties.class);
            assertThat(properties.sources()).hasSize(2);
            assertThat(properties.sources().get(0).name()).isEqualTo("Anime News Network");
            assertThat(properties.refresh().enabled()).isTrue();
            assertThat(properties.refresh().fixedDelay()).isEqualTo(Duration.ofMinutes(30));
            assertThat(properties.latestSize()).isEqualTo(10);
        });
    }

    @Test
    void overridesDefaultsAndDefaultsSourcesToEmpty() {
        runner.withPropertyValues(
                "anime-news.refresh.enabled=false",
                "anime-news.refresh.fixed-delay=PT5M",
                "anime-news.latest-size=25"
        ).run(context -> {
            AnimeNewsProperties properties = context.getBean(AnimeNewsProperties.class);
            assertThat(properties.refresh().enabled()).isFalse();
            assertThat(properties.refresh().fixedDelay()).isEqualTo(Duration.ofMinutes(5));
            assertThat(properties.latestSize()).isEqualTo(25);
            assertThat(properties.sources()).isEmpty();
        });
    }

    @EnableConfigurationProperties(AnimeNewsProperties.class)
    static class TestConfig {
    }
}
