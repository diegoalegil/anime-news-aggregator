package io.github.diegoalegil.animefeed.parse;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.DateTimeException;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Parses feed dates into {@link OffsetDateTime}. RSS uses RFC-822 style dates
 * (with numeric offsets or named zones); Atom uses RFC-3339/ISO-8601. Unparseable
 * or missing values yield {@code null} so the caller can fall back to fetch time
 * rather than dropping the item.
 */
final class FeedDateParser {

    private static final Logger LOG = System.getLogger(FeedDateParser.class.getName());

    private static final List<DateTimeFormatter> RSS_FORMATS = List.of(
            DateTimeFormatter.RFC_1123_DATE_TIME,
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm zzz", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH));

    OffsetDateTime parseRfc822(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        for (DateTimeFormatter format : RSS_FORMATS) {
            try {
                return ZonedDateTime.parse(trimmed, format).toOffsetDateTime();
            } catch (DateTimeException ignored) {
                // try the next supported format
            }
        }
        LOG.log(Level.DEBUG, () -> "Could not parse RSS date '" + value + "'");
        return null;
    }

    OffsetDateTime parseRfc3339(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        try {
            return OffsetDateTime.parse(trimmed);
        } catch (DateTimeException primary) {
            try {
                return ZonedDateTime.parse(trimmed).toOffsetDateTime();
            } catch (DateTimeException secondary) {
                LOG.log(Level.DEBUG, () -> "Could not parse Atom date '" + value + "'");
                return null;
            }
        }
    }
}
