create table news_item (
    id                uuid         primary key,
    title             text         not null,
    normalized_title  text         not null,
    slug              varchar(255) not null,
    summary           text,
    source_name       varchar(200) not null,
    source_url        text,
    original_url      text,
    canonical_url     text,
    image_url         text,
    author            text,
    published_at      timestamptz  not null,
    fetched_at        timestamptz  not null,
    updated_at        timestamptz  not null,
    external_id       text,
    content_hash      varchar(64)  not null,
    deduplication_key varchar(64)  not null,
    language          varchar(20),
    constraint uq_news_item_deduplication_key unique (deduplication_key)
);

-- Read paths sort by recency and filter by source / canonical URL.
create index idx_news_item_published_at on news_item (published_at desc);
create index idx_news_item_source_name on news_item (source_name);
create index idx_news_item_canonical_url on news_item (canonical_url);
