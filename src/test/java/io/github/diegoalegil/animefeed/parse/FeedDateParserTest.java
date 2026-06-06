package io.github.diegoalegil.animefeed.parse;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class FeedDateParserTest {

    private final FeedDateParser parser = new FeedDateParser();

    @Test
    void parsesRfc822WithNumericOffset() {
        OffsetDateTime parsed = parser.parseRfc822("Wed, 03 Jun 2026 14:07:13 -0400");
        assertThat(parsed).isNotNull();
        assertThat(parsed.getYear()).isEqualTo(2026);
    }

    @Test
    void parsesRfc822WithNamedZone() {
        assertThat(parser.parseRfc822("Wed, 03 Jun 2026 09:00:00 GMT")).isNotNull();
    }

    @Test
    void ignoresWrongDayOfWeek() {
        // 27 May 2026 fue miércoles; un feed que pone "Tue" no debe perder la fecha.
        OffsetDateTime parsed = parser.parseRfc822("Tue, 27 May 2026 10:00:00 GMT");
        assertThat(parsed).isNotNull();
        assertThat(parsed.getDayOfMonth()).isEqualTo(27);
        assertThat(parsed.getYear()).isEqualTo(2026);
    }

    @Test
    void parsesRfc822WithoutDayOfWeek() {
        assertThat(parser.parseRfc822("27 May 2026 10:00:00 GMT")).isNotNull();
    }

    @Test
    void parsesRfc822SingleDigitDay() {
        assertThat(parser.parseRfc822("Mon, 3 Jun 2026 09:00:00 +0000")).isNotNull();
    }

    @Test
    void parsesRfc3339() {
        OffsetDateTime parsed = parser.parseRfc3339("2026-06-03T11:30:00Z");
        assertThat(parsed).isNotNull();
        assertThat(parsed.getYear()).isEqualTo(2026);
    }

    @Test
    void parsesRfc3339WithOffset() {
        assertThat(parser.parseRfc3339("2026-06-03T10:00:00+09:00")).isNotNull();
    }

    @Test
    void returnsNullOnUnparseableValue() {
        assertThat(parser.parseRfc822("not a date")).isNull();
        assertThat(parser.parseRfc3339("nope")).isNull();
    }

    @Test
    void returnsNullOnBlankOrNull() {
        assertThat(parser.parseRfc822(null)).isNull();
        assertThat(parser.parseRfc822("  ")).isNull();
        assertThat(parser.parseRfc3339(null)).isNull();
        assertThat(parser.parseRfc3339("")).isNull();
    }
}
