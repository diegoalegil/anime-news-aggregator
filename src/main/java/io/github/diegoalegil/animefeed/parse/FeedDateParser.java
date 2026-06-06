package io.github.diegoalegil.animefeed.parse;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.DateTimeException;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Parses feed dates into {@link OffsetDateTime}. RSS uses RFC-822 style dates
 * (with numeric offsets or named zones); Atom uses RFC-3339/ISO-8601. Unparseable
 * or missing values yield {@code null} so the caller can fall back to fetch time
 * rather than dropping the item.
 */
final class FeedDateParser {

    private static final Logger LOG = System.getLogger(FeedDateParser.class.getName());

    // Formatos SIN día de la semana a propósito: lo eliminamos del valor antes
    // de parsear (ver parseRfc822). Validar el día contra la fecha descartaría
    // fechas válidas, porque feeds reales lo traen mal con frecuencia; ROME, el
    // estándar de facto, lo ignora, así que nosotros también.
    private static final List<DateTimeFormatter> RSS_FORMATS = List.of(
            DateTimeFormatter.ofPattern("d MMM yyyy HH:mm:ss zzz", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMM yyyy HH:mm:ss Z", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMM yyyy HH:mm zzz", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMM yyyy HH:mm Z", Locale.ENGLISH));

    private static final Pattern LEADING_DAY_OF_WEEK = Pattern.compile("^[A-Za-z]{1,9},\\s*");

    OffsetDateTime parseRfc822(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        // Quita el día de la semana opcional ("Tue, "): así un día mal puesto no
        // invalida una fecha por lo demás correcta.
        String trimmed = LEADING_DAY_OF_WEEK.matcher(value.trim()).replaceFirst("");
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
