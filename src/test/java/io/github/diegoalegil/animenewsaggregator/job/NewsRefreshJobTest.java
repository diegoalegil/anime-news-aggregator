package io.github.diegoalegil.animenewsaggregator.job;

import io.github.diegoalegil.animenewsaggregator.config.AnimeNewsProperties;
import io.github.diegoalegil.animenewsaggregator.news.service.NewsAggregationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NewsRefreshJobTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(NewsAggregationService.class, () -> Mockito.mock(NewsAggregationService.class))
            .withBean(AnimeNewsProperties.class, () -> new AnimeNewsProperties(null, List.of(), 10))
            .withUserConfiguration(NewsRefreshJob.class);

    @Test
    void jobIsRegisteredWhenRefreshEnabledOrMissing() {
        runner.run(context -> assertThat(context).hasSingleBean(NewsRefreshJob.class));
    }

    @Test
    void jobIsAbsentWhenRefreshDisabled() {
        runner.withPropertyValues("anime-news.refresh.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(NewsRefreshJob.class));
    }
}
