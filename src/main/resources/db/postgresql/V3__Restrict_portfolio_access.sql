-- Only the backend DB connection accesses this schema; it is not a Data API schema.
REVOKE ALL ON SCHEMA portfolio FROM PUBLIC;
ALTER TABLE portfolio.posts ENABLE ROW LEVEL SECURITY;
ALTER TABLE portfolio.post_links ENABLE ROW LEVEL SECURITY;
ALTER TABLE portfolio.media ENABLE ROW LEVEL SECURITY;
ALTER TABLE portfolio.post_images ENABLE ROW LEVEL SECURITY;
-- No browser policies: the table owner used by the backend performs authorized operations.
