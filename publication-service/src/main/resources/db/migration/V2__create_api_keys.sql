CREATE TABLE clients
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE api_keys
(
    id           BIGSERIAL PRIMARY KEY,
    client_id    BIGINT references clients (id) NOT NULL,
    key_prefix   VARCHAR(12)              NOT NULL UNIQUE,
    secret_hash  VARCHAR(64)              NOT NULL UNIQUE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at   TIMESTAMP WITH TIME ZONE,
    last_used_at TIMESTAMP WITH TIME ZONE
);
