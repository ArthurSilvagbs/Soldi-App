CREATE TABLE refresh_token (
    id_refresh_token UUID NOT NULL,
    id_user UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    revoked_at TIMESTAMP,
    created_at TIMESTAMP,
    CONSTRAINT pk_refresh_token PRIMARY KEY (id_refresh_token),
    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_token_id_user FOREIGN KEY (id_user) REFERENCES users (id_user) ON DELETE CASCADE
);

CREATE INDEX idx_refresh_token_id_user ON refresh_token (id_user);
