package io.github.diegoalegil.animenewsaggregator.config;

import io.github.diegoalegil.animenewsaggregator.feed.FeedSource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;

/**
 * Configuration for the aggregator, bound from {@code anime-news.*}.
 *
 * @param refresh     scheduler settings
 * @param sources     feeds to aggregate
 * @param latestSize  number of items returned by the "latest" endpoint
 */
@ConfigurationProperties("anime-news")
@Validated
public record AnimeNewsProperties(
        @Valid Refresh refresh,
        List<@Valid FeedSource> sources,
        @DefaultValue("10") @Min(1) @Max(100) int latestSize) {

    public AnimeNewsProperties {
        if (refresh == null) {
            refresh = new Refresh(true, Duration.ofMinutes(30));
        }
        if (sources == null) {
            sources = List.of();
        }
    }

    /**
     * Scheduler settings.
     *
     * @param enabled    whether the scheduled refresh runs
     * @param fixedDelay delay between the end of one run and the start of the next
     */
    public record Refresh(
            @DefaultValue("true") boolean enabled,
            @DefaultValue("PT30M") Duration fixedDelay) {
    }
}
