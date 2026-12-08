CREATE TABLE portfolio.login_sessions (
    id UUID PRIMARY KEY,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    subject VARCHAR(255) NOT NULL,
    email VARCHAR(320) NOT NULL,
    display_name TEXT NOT NULL,
    idle_expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    absolute_expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX login_sessions_expiry_idx ON portfolio.login_sessions(idle_expires_at);
