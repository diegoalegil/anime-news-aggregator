# anime-news-aggregator

A small, self-contained backend service that aggregates anime news from multiple
RSS and Atom feeds. It fetches feeds over HTTP, parses the XML robustly, normalizes
and **deduplicates** the items, stores them in PostgreSQL, refreshes them on a
schedule, and exposes a read-only REST API to query them.

Translation, summarization and automatic publishing are **out of scope** for this
version.

---

## Objectives

This project is a portfolio piece focused on backend fundamentals:

- Java 21 and Spring Boot 4
- HTTP clients, timeouts and bounded input handling
- Robust, secure XML parsing (RSS 2.0 and Atom)
- Data normalization and deduplication
- PostgreSQL persistence with Flyway migrations and idempotent upserts
- Scheduling and resilient batch processing
- A clean REST API with DTOs, validation and RFC 7807 error responses
- A layered architecture with meaningful unit and integration tests

## Tech stack

| Area | Choice |
|------|--------|
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 (Spring Framework 7) |
| Build | Maven (wrapper included) |
| Persistence | Spring Data JPA + PostgreSQL 18 |
| Migrations | Flyway |
| HTTP client | Spring `RestClient` |
| Validation | Jakarta Bean Validation |
| Tests | JUnit 5, Mockito, Testcontainers |
| Coverage | JaCoCo |
| Local infra | Docker Compose |

## Architecture

Base package: `io.github.diegoalegil.animenewsaggregator`.

```
config/    AnimeNewsProperties (validated), AppConfig (Clock), SchedulingConfig
feed/      FeedClient (RestClient + size limit), SecureXmlDocumentLoader,
           FeedParser + Rss20FeedParser + AtomFeedParser + FeedParserDispatcher,
           FeedDateParser, FeedItem, FeedSource
news/
  domain/  NewsItem (entity), NewsItemRepository, NewsItemSpecifications
  service/ NewsAggregationService, NewsItemService (upsert + queries),
           NewsDeduplicationService, NewsNormalizer, RefreshStats, UpsertResult
  api/     NewsController, NewsResponse, NewsSearchRequest, ApiExceptionHandler
job/       NewsRefreshJob (scheduled)
support/   UrlNormalizer, SlugGenerator, HashGenerator
```

Refresh flow:

```
NewsRefreshJob → NewsAggregationService
   → FeedClient.fetch(url)            (HTTP, timeouts, size cap)
   → FeedParserDispatcher.parse(xml)  (secure DOM → RSS/Atom parser)
   → map to NewsItem                  (normalize, canonicalize URL, slug, hashes, key)
   → NewsItemService.upsertAll(...)   (collapse batch, preload, insert/update)
```

## Getting started

### Prerequisites

- JDK 21 (the build **enforces** Java 21 via the Maven Enforcer plugin)
- Docker (for PostgreSQL and for the Testcontainers-based tests)

> If your default JDK is newer than 21, point `JAVA_HOME` at a JDK 21 when invoking
> the wrapper, e.g. `JAVA_HOME=/path/to/jdk-21 ./mvnw ...`.

### Start PostgreSQL

```bash
docker compose up -d
docker compose ps
```

This starts `postgres:18.2-alpine` with database/user/password all set to
`anime_news` (a local, non-secret development credential).

If you already have something listening on port 5432, override the host port
(both Compose and the application honour the same variable):

```bash
ANIME_NEWS_DB_PORT=5433 docker compose up -d
ANIME_NEWS_DB_PORT=5433 ./mvnw spring-boot:run
```

### Run the application

```bash
./mvnw spring-boot:run
```

The app starts on port `8080`. With the `spring-boot-docker-compose` dev dependency
present, running the app will also start the Compose database automatically.
Shortly after startup the scheduler fetches the configured feeds and persists the
news items.

### Run the tests

```bash
./mvnw clean verify
```

This runs the unit tests, the Testcontainers-backed integration tests and the
full-stack API test, then writes a JaCoCo coverage report to
`target/site/jacoco/index.html`. A running Docker daemon is required.

## REST API

Base path: `/api/v1/news`.

| Method & path | Description |
|---------------|-------------|
| `GET /api/v1/news` | Paginated list, newest first. Filters: `source`, `from`, `to`, `q` |
| `GET /api/v1/news/{id}` | Single item by UUID (404 if absent) |
| `GET /api/v1/news/latest` | The most recent items (count from configuration) |

Query parameters for the list endpoint:

- `page`, `size` — pagination (default size 20, **max 100**)
- `source` — exact source name
- `from`, `to` — ISO-8601 instants on `publishedAt` (`from` must be ≤ `to`)
- `q` — case-insensitive substring match on the title

### Examples

```bash
# Latest items
curl -s http://localhost:8080/api/v1/news/latest

# Page 0, 5 per page (newest first)
curl -s "http://localhost:8080/api/v1/news?page=0&size=5"

# Filter by source and search the title
curl -s "http://localhost:8080/api/v1/news?source=Anime%20News%20Network&q=season"

# Date range
curl -s "http://localhost:8080/api/v1/news?from=2026-06-01T00:00:00Z&to=2026-06-30T23:59:59Z"

# A single item
curl -s http://localhost:8080/api/v1/news/<uuid>
```

Errors are returned as RFC 7807 problem responses (`application/problem+json`),
for example a 404:

```json
{ "type": "about:blank", "title": "News item not found", "status": 404, "detail": "No news item found with id ..." }
```

## Configuration

All settings live in `src/main/resources/application.yml` under `anime-news` and
standard Spring keys.

| Property | Default | Meaning |
|----------|---------|---------|
| `anime-news.refresh.enabled` | `true` | Enable the scheduled refresh |
| `anime-news.refresh.fixed-delay` | `PT30M` | Delay between refreshes (ISO-8601) |
| `anime-news.latest-size` | `10` | Items returned by `/latest` |
| `anime-news.http.max-response-bytes` | `5242880` | Max feed response size (5 MiB) |
| `anime-news.sources` | 3 feeds | Configured feeds (name + url) |
| `spring.http.client.connect-timeout` | `5s` | HTTP connect timeout |
| `spring.http.client.read-timeout` | `10s` | HTTP read timeout |
| `spring.data.web.pageable.max-page-size` | `100` | Hard cap on page size |

### Configured RSS sources

- **Anime News Network** — `https://www.animenewsnetwork.com/all/rss.xml`
- **MyAnimeList News** — `https://myanimelist.net/rss.php?type=news`
- **Otaku News** — `https://www.otakunews.com/rss/rss.xml`

All three are RSS 2.0. Atom support is implemented and verified with test fixtures.

## Deduplication

Items are deduplicated within a feed, across feeds and across runs:

1. **URL canonicalization** (`UrlNormalizer`): lowercase the host, drop the default
   port and fragment, remove tracking parameters (`utm_*`, `fbclid`, …), sort the
   remaining query and strip trailing slashes. The operation is idempotent.
2. **Title normalization** (`NewsNormalizer`): lowercase, collapse whitespace and
   strip punctuation.
3. **Deduplication key**: `sha256("url:" + canonicalUrl)`, or
   `sha256("title:" + source + "|" + normalizedTitle)` when there is no URL. The
   `url:` / `title:` prefix prevents the two key types from colliding.
4. **Content hash**: `sha256(normalizedTitle + NUL + normalizedSummary)` detects
   upstream edits so stored items can be refreshed.

The database enforces a unique constraint on the deduplication key; persistence
preloads existing rows in one query and inserts or updates accordingly.

## Scheduling

`NewsRefreshJob` runs on a configurable fixed delay using a single-threaded
scheduler, with an in-process guard that skips a run while a previous one is still
in progress. Each source is fetched, parsed and persisted independently: a failure
in one source is logged and counted but never aborts the run or rolls back the
others. Every run logs a summary (sources processed/failed, items read, inserted,
updated, unchanged).

## Testing

- **Unit tests** (no Docker): URL/slug/hash utilities, normalization, deduplication,
  the RSS and Atom parsers (real feed shapes, malformed items, and rejection of XXE
  and entity-expansion payloads), the date parser, and the HTTP client against a
  local loopback server (including the size limit).
- **Integration tests** (Testcontainers PostgreSQL): repository constraints and the
  idempotent upsert.
- **Full-stack test**: boots the app against PostgreSQL (Flyway + Hibernate
  `validate`) and drives the API through MockMvc.

No test depends on the live internet; the real feeds are only contacted when you run
the application.

## Technical decisions

- **Spring Boot 4.0.6 on Java 21.** The build pins Java 21 with the Enforcer plugin
  and `maven.compiler.release`, so it is reproducible regardless of the default JDK.
- **Hand-written, secure DOM parser** instead of a feed library: it keeps the
  dependency tree small and demonstrates safe XML handling (DTDs disabled). DOM is
  appropriate because feed documents are small; streaming (StAX) would only matter
  for very large documents.
- **Flyway owns the schema; Hibernate runs in `validate` mode.** Migrations are
  explicit and reviewable, and boot-time validation catches entity/schema drift.
- **`OffsetDateTime` (UTC) → `timestamptz`** for clean, unambiguous time handling.
- **JPA Specifications** for the optional search filters, which avoids the
  PostgreSQL "untyped null parameter" problem of `(:param is null or …)` JPQL.
- **DTOs only across the API**; the JPA entity never leaves the service layer.

## Limitations

- The same story published by two sites (different URLs) is stored as two items by
  design; cross-publisher clustering is not attempted.
- Title search uses SQL `LIKE`, not full-text search.
- A fixed single instance is assumed (single-threaded scheduler, no distributed
  locking).
- Items without a publish date fall back to their fetch time.

## Roadmap

- Full-text search (PostgreSQL `tsvector`)
- More sources and per-source language/category configuration
- Optional caching layer and pagination metadata via `PagedModel`
- Observability (metrics, health details) and a container image
