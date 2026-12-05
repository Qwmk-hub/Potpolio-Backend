CREATE SCHEMA IF NOT EXISTS portfolio;
CREATE TABLE portfolio.posts (
    id UUID PRIMARY KEY,
    section VARCHAR(24) NOT NULL CHECK (section IN ('about','awards','activities','leadership','projects','etc','contact','video','photos')),
    title VARCHAR(180) NOT NULL,
    subtitle VARCHAR(220) NOT NULL DEFAULT '',
    summary VARCHAR(600) NOT NULL DEFAULT '',
    body TEXT NOT NULL,
    period VARCHAR(80) NOT NULL DEFAULT '',
    sort_date DATE NOT NULL,
    in_progress BOOLEAN NOT NULL DEFAULT FALSE,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX posts_date_idx ON portfolio.posts(sort_date DESC);
CREATE TABLE portfolio.post_links (
    post_id UUID NOT NULL REFERENCES portfolio.posts(id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    label VARCHAR(80) NOT NULL,
    url VARCHAR(2000) NOT NULL,
    PRIMARY KEY(post_id,position)
);
CREATE TABLE portfolio.media (
    id UUID PRIMARY KEY,
    path VARCHAR(200) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    content_type VARCHAR(32) NOT NULL,
    size BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE TABLE portfolio.post_images (
    post_id UUID NOT NULL REFERENCES portfolio.posts(id) ON DELETE CASCADE,
    media_id UUID NOT NULL REFERENCES portfolio.media(id),
    position INTEGER NOT NULL,
    PRIMARY KEY(post_id,position),
    UNIQUE(post_id,media_id)
);
