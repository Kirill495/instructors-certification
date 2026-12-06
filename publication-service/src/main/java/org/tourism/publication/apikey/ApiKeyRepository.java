package org.tourism.publication.apikey;

import java.sql.Types;
import java.time.ZonedDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiKeyRepository {

    private static final String FIND_BY_PREFIX_QUERY =
            """
        SELECT
            keys.id
            , keys.client_id
            , keys.key_prefix as prefix
            , keys.secret_hash
            , keys.created_at
            , keys.revoked_at
            , keys.last_used_at
            FROM
               api_keys as keys
            WHERE
               keys.key_prefix = :prefix
        """;

    private static final String REVOKE_QUERY =
            """
        UPDATE api_keys SET revoked_at = :revoked_at WHERE key_prefix = :prefix
        """;

    private static final String CREATE_QUERY =
            """
        INSERT INTO api_keys(client_id, key_prefix, secret_hash, created_at)
        VALUES (:client_id, :prefix, :secret_hash, :created_at)
        """;

    private static final String PREFIX_PARAM = "prefix";

    private final JdbcClient jdbcClient;

    public Optional<StoredApiKey> findByPrefix(String prefix) {
        return jdbcClient
                .sql(FIND_BY_PREFIX_QUERY)
                .param(PREFIX_PARAM, prefix)
                .query(StoredApiKey.class)
                .optional();
    }

    public void revokeAPIKey(String prefix, ZonedDateTime timeStamp) {
        jdbcClient
                .sql(REVOKE_QUERY)
                .param(PREFIX_PARAM, prefix)
                .param("revoked_at", timeStamp.toOffsetDateTime(), Types.TIMESTAMP_WITH_TIMEZONE)
                .update();
    }

    public void saveKey(StoredApiKey dto) {
        jdbcClient
                .sql(CREATE_QUERY)
                .param("client_id", dto.clientId())
                .param(PREFIX_PARAM, dto.prefix())
                .param("secret_hash", dto.secretHash())
                .param("created_at", dto.createdAt(), Types.TIMESTAMP_WITH_TIMEZONE)
                .update();
    }

    public Optional<ApiClient> findClient(String name) {
        return jdbcClient
                .sql("SELECT id, name FROM clients WHERE name = :name")
                .param("name", name)
                .query(ApiClient.class)
                .optional();
    }

    public ApiClient createClient(String name) {
        Long id =
                jdbcClient
                        .sql(
                                """
                    INSERT INTO clients(name) VALUES(:name) RETURNING id
                """)
                        .param("name", name)
                        .query(Long.class)
                        .single();
        return new ApiClient(id, name);
    }
}
