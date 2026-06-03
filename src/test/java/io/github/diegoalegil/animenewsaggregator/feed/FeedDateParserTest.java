package io.github.diegoalegil.animenewsaggregator.feed;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class FeedDateParserTest {

    private final FeedDateParser parser = new FeedDateParser();

    @Test
    void parsesRfc822WithNumericOffset() {
        assertThat(parser.parseRfc822("Wed, 03 Jun 2026 14:07:13 -0400"))
                .isEqualTo(OffsetDateTime.parse("2026-06-03T14:07:13-04:00"));
    }

    @Test
    void parsesRfc822WithNamedZone() {
        assertThat(parser.parseRfc822("Wed, 03 Jun 2026 14:07:13 GMT"))
                .isEqualTo(OffsetDateTime.parse("2026-06-03T14:07:13Z"));
    }

    @Test
    void returnsNullForBlankOrUnparseableRssDate() {
        assertThat(parser.parseRfc822(null)).isNull();
        assertThat(parser.parseRfc822("   ")).isNull();
        assertThat(parser.parseRfc822("not a date")).isNull();
    }

    @Test
    void parsesRfc3339AtomDates() {
        assertThat(parser.parseRfc3339("2026-06-03T14:07:13Z"))
                .isEqualTo(OffsetDateTime.parse("2026-06-03T14:07:13Z"));
        assertThat(parser.parseRfc3339("2026-06-03T23:07:13+09:00"))
                .isEqualTo(OffsetDateTime.parse("2026-06-03T23:07:13+09:00"));
    }

    @Test
    void returnsNullForBlankOrUnparseableAtomDate() {
        assertThat(parser.parseRfc3339(null)).isNull();
        assertThat(parser.parseRfc3339("nonsense")).isNull();
    }
}
