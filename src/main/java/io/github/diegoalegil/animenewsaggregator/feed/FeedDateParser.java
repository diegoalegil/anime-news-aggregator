package io.github.diegoalegil.animenewsaggregator.feed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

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
@Component
public class FeedDateParser {

    private static final Logger log = LoggerFactory.getLogger(FeedDateParser.class);

    private static final List<DateTimeFormatter> RSS_FORMATS = List.of(
            DateTimeFormatter.RFC_1123_DATE_TIME,
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm zzz", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH));

    public OffsetDateTime parseRfc822(String value) {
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
        log.debug("Could not parse RSS date '{}'", value);
        return null;
    }

    public OffsetDateTime parseRfc3339(String value) {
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
                log.debug("Could not parse Atom date '{}'", value);
                return null;
            }
        }
    }
}
