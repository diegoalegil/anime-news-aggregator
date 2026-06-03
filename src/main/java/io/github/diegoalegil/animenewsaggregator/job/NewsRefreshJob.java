package io.github.diegoalegil.animenewsaggregator.job;

import io.github.diegoalegil.animenewsaggregator.config.AnimeNewsProperties;
import io.github.diegoalegil.animenewsaggregator.news.service.NewsAggregationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Periodically refreshes news from the configured sources. The bean only exists
 * when {@code anime-news.refresh.enabled} is true (the default), so tests and
 * deployments can switch it off cleanly. A guard skips a run if a previous one is
 * still in progress.
 */
@Component
@ConditionalOnProperty(prefix = "anime-news.refresh", name = "enabled", havingValue = "true", matchIfMissing = true)
public class NewsRefreshJob {

    private static final Logger log = LoggerFactory.getLogger(NewsRefreshJob.class);

    private final NewsAggregationService aggregationService;
    private final AnimeNewsProperties properties;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public NewsRefreshJob(NewsAggregationService aggregationService, AnimeNewsProperties properties) {
        this.aggregationService = aggregationService;
        this.properties = properties;
    }

    @Scheduled(fixedDelayString = "${anime-news.refresh.fixed-delay}", initialDelay = 15, timeUnit = TimeUnit.SECONDS)
    public void refresh() {
        if (!running.compareAndSet(false, true)) {
            log.info("Skipping news refresh: a previous run is still in progress");
            return;
        }
        try {
            log.info("Starting scheduled news refresh ({} sources configured)", properties.sources().size());
            aggregationService.refresh(properties.sources());
        } catch (RuntimeException e) {
            log.error("Scheduled news refresh failed", e);
        } finally {
            running.set(false);
        }
    }
}
