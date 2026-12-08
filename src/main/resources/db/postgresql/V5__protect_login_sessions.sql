ALTER TABLE portfolio.login_sessions ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON portfolio.login_sessions FROM PUBLIC;
-- The backend table owner accesses sessions; no browser/Data API policies are granted.
