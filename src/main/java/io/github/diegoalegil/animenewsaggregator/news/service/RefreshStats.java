package io.github.diegoalegil.animenewsaggregator.news.service;

/**
 * Summary of a single refresh run, logged when the job finishes.
 */
public record RefreshStats(
        int sourcesProcessed,
        int sourcesFailed,
        int itemsRead,
        int inserted,
        int updated,
        int unchanged) {

    public int saved() {
        return inserted + updated;
    }
}
