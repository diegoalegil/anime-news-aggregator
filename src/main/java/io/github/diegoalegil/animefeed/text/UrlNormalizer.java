package io.github.diegoalegil.animefeed.text;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Normalizes URLs into a canonical form for deduplication: lowercases the
 * scheme and host, drops the default port and fragment, removes common tracking
 * query parameters, sorts the remaining ones and strips trailing slashes.
 *
 * <p>The operation is idempotent: {@code normalize(normalize(x)) == normalize(x)}.
 * Inputs that cannot be parsed as a URL are returned trimmed (best effort), and a
 * {@code null} or blank input yields an empty {@link Optional}.
 */
public final class UrlNormalizer {

    private static final Set<String> TRACKING_PARAM_PREFIXES = Set.of("utm_");

    private static final Set<String> TRACKING_PARAMS = Set.of(
            "fbclid", "gclid", "gclsrc", "dclid", "msclkid", "yclid",
            "mc_cid", "mc_eid", "igshid", "ref_src", "_hsenc", "_hsmi");

    private UrlNormalizer() {
    }

    /**
     * Canonicalizes a URL for deduplication.
     *
     * @param rawUrl the URL to normalize (may be {@code null})
     * @return the canonical URL, the trimmed input if it is not a parseable URL,
     *         or an empty {@link Optional} if the input is null/blank
     */
    public static Optional<String> normalize(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return Optional.empty();
        }
        String trimmed = rawUrl.trim();
        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException e) {
            return Optional.of(trimmed);
        }
        if (uri.getHost() == null || uri.getScheme() == null) {
            return Optional.of(trimmed);
        }

        String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        int port = isDefaultPort(scheme, uri.getPort()) ? -1 : uri.getPort();

        StringBuilder result = new StringBuilder();
        result.append(scheme).append("://").append(host);
        if (port != -1) {
            result.append(':').append(port);
        }
        result.append(normalizePath(uri.getRawPath()));
        normalizeQuery(uri.getRawQuery()).ifPresent(query -> result.append('?').append(query));
        return Optional.of(result.toString());
    }

    private static boolean isDefaultPort(String scheme, int port) {
        return (port == 80 && scheme.equals("http")) || (port == 443 && scheme.equals("https"));
    }

    private static String normalizePath(String rawPath) {
        if (rawPath == null || rawPath.isEmpty() || rawPath.equals("/")) {
            return "";
        }
        String path = rawPath;
        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private static Optional<String> normalizeQuery(String rawQuery) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return Optional.empty();
        }
        List<String> kept = new ArrayList<>();
        for (String pair : rawQuery.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int equals = pair.indexOf('=');
            String key = (equals >= 0 ? pair.substring(0, equals) : pair).toLowerCase(Locale.ROOT);
            if (!isTrackingParam(key)) {
                kept.add(pair);
            }
        }
        if (kept.isEmpty()) {
            return Optional.empty();
        }
        Collections.sort(kept);
        return Optional.of(String.join("&", kept));
    }

    private static boolean isTrackingParam(String key) {
        if (TRACKING_PARAMS.contains(key)) {
            return true;
        }
        return TRACKING_PARAM_PREFIXES.stream().anyMatch(key::startsWith);
    }
}
