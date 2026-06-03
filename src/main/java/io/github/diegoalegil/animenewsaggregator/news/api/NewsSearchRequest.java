package io.github.diegoalegil.animenewsaggregator.news.api;

import jakarta.validation.constraints.AssertTrue;

import java.time.OffsetDateTime;

/**
 * Query parameters for the news list endpoint. All fields are optional;
 * {@code from} must not be after {@code to}.
 */
public record NewsSearchRequest(String source, OffsetDateTime from, OffsetDateTime to, String q) {

    @AssertTrue(message = "'from' must be earlier than or equal to 'to'")
    public boolean isValidRange() {
        return from == null || to == null || !from.isAfter(to);
    }
}
