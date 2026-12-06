DELETE FROM publication.api_keys;

DELETE FROM publication.clients;

INSERT INTO publication.clients(id, name)
VALUES
    (1, 'client-1'),
    (2, 'client-2');

SELECT setval(
       pg_get_serial_sequence('publication.clients', 'id'),
       COALESCE((SELECT MAX(id) FROM publication.clients), 1),
       true
);

INSERT INTO publication.api_keys(client_id, key_prefix, secret_hash, created_at)
VALUES
    (1, 'prefix-1', 'key-secretHash-1', '2026-01-01T00:00:00+03:00'),
    (1, 'prefix-2', 'key-secretHash-2', '2026-02-01T00:00:00+03:00')
