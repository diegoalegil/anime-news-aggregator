# Changelog

All notable changes to anime-feed-parser are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html):
`MAJOR.MINOR.PATCH` — breaking changes bump MAJOR, backwards-compatible features
bump MINOR, and fixes bump PATCH. As of 1.0.0 the public API is considered stable.

## [Unreleased]

## [1.0.1] - 2026-06-06

### Fixed
- RSS date parsing no longer rejects a date because of a wrong day-of-week. Real
  feeds frequently mislabel the weekday (e.g. `Tue` for a Wednesday); the optional
  day-of-week is now stripped before parsing, so an otherwise valid date is kept
  instead of dropped (matching ROME's tolerance). Single-digit days are also
  accepted.

## [1.0.0] - 2026-06-06

First stable release. A framework-agnostic RSS 2.0 and Atom feed parser for Java
21 with no runtime dependencies (JDK only). The public API
(`FeedIngestor`, `FeedParserDispatcher`, `FeedClient`/`FeedHttpConfig`, the
`model` records and the `text` helpers) is now considered stable.

### Added
- `FeedIngestor` — the recommended entry point: fetch + parse (RSS/Atom,
  auto-detected) + normalize into deduplication-ready `NormalizedItem`s. Methods
  `ingest`, `ingestBytes` (no network) and `fetchAndParse` (raw).
- `FeedParserDispatcher` — parses RSS 2.0 and Atom bytes into `FeedItem`s,
  handling common anime extensions (`media:thumbnail`/`media:content`,
  `dc:creator`, `content:encoded`). XML is loaded with a hardened, XXE-safe
  parser (DTDs disabled, blocking external entities and entity-expansion
  "billion laughs" attacks). Malformed individual items are skipped, never
  aborting the document.
- `FeedClient` + `FeedHttpConfig` — JDK `HttpClient` fetcher that follows
  redirects (required by Anime News Network / FeedBurner) and enforces a hard
  response-size cap while streaming.
- `text` helpers — `UrlNormalizer` (idempotent canonical URLs), `HashGenerator`
  (stable SHA-256), `TextNormalizer` (title normalization + content hash),
  `SlugGenerator` and `DeduplicationKeyBuilder` (URL-or-title dedup keys with
  in-batch collapse).
- `model` records — `FeedSource`, `FeedItem` and `NormalizedItem`.

[Unreleased]: https://github.com/diegoalegil/anime-feed-parser/compare/v1.0.1...HEAD
[1.0.1]: https://github.com/diegoalegil/anime-feed-parser/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/diegoalegil/anime-feed-parser/releases/tag/v1.0.0
