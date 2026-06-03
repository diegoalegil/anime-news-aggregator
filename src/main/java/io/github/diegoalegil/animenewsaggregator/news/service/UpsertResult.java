package io.github.diegoalegil.animenewsaggregator.news.service;

/**
 * Outcome of persisting a batch of news items.
 */
public record UpsertResult(int inserted, int updated, int unchanged) {

    public static UpsertResult empty() {
        return new UpsertResult(0, 0, 0);
    }

    public int total() {
        return inserted + updated + unchanged;
    }
}
