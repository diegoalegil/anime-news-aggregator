# anime-feed-parser

A small, framework-agnostic **RSS 2.0 and Atom feed parser** for Java 21, built
for anime news sources. No runtime dependencies — just the JDK
(`java.net.http`, the `javax.xml` DOM and `System.Logger`).

It fetches a feed, parses it (format auto-detected), and normalizes each entry
into a deduplication-ready item. It deliberately stops there: persistence,
translation, publication status and scheduling are the caller's concern.

## Install

Maven:

```xml
<dependency>
    <groupId>io.github.diegoalegil</groupId>
    <artifactId>anime-feed-parser</artifactId>
    <version>1.0.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("io.github.diegoalegil:anime-feed-parser:1.0.0")
```

## Quick start

```java
import io.github.diegoalegil.animefeed.FeedIngestor;
import io.github.diegoalegil.animefeed.model.FeedSource;
import io.github.diegoalegil.animefeed.model.NormalizedItem;

FeedIngestor ingestor = FeedIngestor.createDefault();

var source = new FeedSource("Anime News Network",
        "https://www.animenewsnetwork.com/all/rss.xml?ann-edition=us");

for (NormalizedItem item : ingestor.ingest(source)) {
    System.out.println(item.title() + " — " + item.canonicalUrl());
}
```

`createDefault()` returns an immutable, thread-safe ingestor you can reuse.

## What it does

- **RSS 2.0 + Atom**, auto-detected from the document root. Handles the common
  anime extensions: `media:thumbnail`/`media:content` images, `dc:creator`
  authors and `content:encoded` full content.
- **Hardened, XXE-safe XML parsing.** DTDs are disabled, which blocks XML
  External Entity and entity-expansion ("billion laughs") attacks.
- **Resilient.** A malformed individual item is skipped; only a document-level
  failure raises `FeedParseException`. HTTP failures raise `FeedFetchException`.
- **Follows redirects** (`HttpClient.Redirect.NORMAL`) — Anime News Network and
  FeedBurner answer with a 301 — and enforces a hard response-size cap while
  streaming.
- **Normalization & deduplication.** Each item becomes a `NormalizedItem` with a
  canonical URL (tracking params dropped), a slug, a content hash and a stable
  deduplication key (URL-based, with a source+title fallback).

## API at a glance

- `FeedIngestor` — entry point (`ingest`, `ingestBytes`, `fetchAndParse`).
- `FeedParserDispatcher` — `parse(byte[]) → List<FeedItem>` if you only need parsing.
- `FeedClient` / `FeedHttpConfig` — the HTTP fetcher and its settings.
- `model` — `FeedSource`, `FeedItem`, `NormalizedItem`.
- `text` — `UrlNormalizer`, `HashGenerator`, `TextNormalizer`, `SlugGenerator`,
  `DeduplicationKeyBuilder`.

## Build

```
./mvnw verify
```

Requires Java 21 (enforced by the build). See [RELEASING.md](RELEASING.md) for
publishing and [CHANGELOG.md](CHANGELOG.md) for the version history.

## License

[MIT](LICENSE).
