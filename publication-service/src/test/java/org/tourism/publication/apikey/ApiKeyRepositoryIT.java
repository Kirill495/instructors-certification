package org.tourism.publication.apikey;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@JdbcTest
@Sql(value = "/test-data-api-keys.sql")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({ApiKeyRepository.class})
@Testcontainers
class ApiKeyRepositoryIT {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired ApiKeyRepository apiKeyRepository;
    @Autowired private JdbcClient jdbcClient;

    @Test
    void testFindByPrefix_whenKeyExists_thenReturnsStoredKey() {
        String prefix = "prefix-1";
        OffsetDateTime createdAt =
                OffsetDateTime.of(
                        LocalDate.of(2026, Month.JANUARY, 1), LocalTime.MIN, ZoneOffset.ofHours(3));
        StoredApiKey key =
                StoredApiKey.builder()
                        .clientId(1)
                        .prefix(prefix)
                        .secretHash("key-secretHash-1")
                        .createdAt(createdAt)
                        .build();
        Optional<StoredApiKey> resultOpt = apiKeyRepository.findByPrefix(prefix);
        assertTrue(resultOpt.isPresent());
        StoredApiKey result = resultOpt.get();

        assertEquals(key.prefix(), result.prefix());
        assertEquals(key.secretHash(), result.secretHash());
        assertEquals(key.createdAt().toInstant(), result.createdAt().toInstant());
        assertEquals(key.clientId(), result.clientId());
        assertNotEquals(0, result.id());
    }

    @Test
    void testRevokeKey_whenKeyExists_thenStoresRevocationTime() {
        String prefix = "prefix-1";
        ZonedDateTime revokedAt =
                ZonedDateTime.of(
                        LocalDateTime.of(LocalDate.of(2026, Month.APRIL, 1), LocalTime.MIN),
                        ZoneOffset.UTC);
        apiKeyRepository.revokeAPIKey(prefix, revokedAt);
        RowKey rowKey1 = getKeyByPrefix(prefix);
        assertNotNull(rowKey1);
        assertNotNull(rowKey1.revokedAt);
        assertEquals(rowKey1.revokedAt.toInstant(), revokedAt.toInstant());

        RowKey rowKey2 = getKeyByPrefix("prefix-2");
        assertNotNull(rowKey2);
        assertNull(rowKey2.revokedAt());
    }

    @Test
    void testSaveKey_whenKeyIsOK_thenStoresNewKey() {
        String prefix = "prefix-3";
        StoredApiKey apiKey =
                StoredApiKey.builder()
                        .clientId(1)
                        .prefix(prefix)
                        .secretHash("prefix-secretHash")
                        .createdAt(
                                OffsetDateTime.of(
                                        LocalDate.of(2026, Month.JANUARY, 1),
                                        LocalTime.MIN,
                                        ZoneOffset.ofHours(2)))
                        .build();
        apiKeyRepository.saveKey(apiKey);
        RowKey r = getKeyByPrefix(prefix);
        assertNotNull(r);
        assertEquals(prefix, r.prefix);
        assertEquals(apiKey.clientId(), r.client);
        assertEquals(apiKey.createdAt().toInstant(), r.createdAt().toInstant());
        assertEquals(apiKey.secretHash(), r.hash());
    }

    @Test
    void testSaveKey_whenClientNotExist_thenStoreFails() {
        String prefix = "prefix-3";
        StoredApiKey apiKey =
                StoredApiKey.builder()
                        .clientId(100)
                        .prefix(prefix)
                        .secretHash("prefix-secretHash")
                        .createdAt(
                                OffsetDateTime.of(
                                        LocalDate.of(2026, Month.JANUARY, 1),
                                        LocalTime.MIN,
                                        ZoneOffset.ofHours(2)))
                        .build();
        assertThrows(DataIntegrityViolationException.class, () -> apiKeyRepository.saveKey(apiKey));
    }

    @Test
    void testSaveKey_whenCreatedAtNotSpecified_thenStoreFails() {
        String prefix = "prefix-3";
        StoredApiKey storedKey =
                StoredApiKey.builder()
                        .clientId(1)
                        .prefix(prefix)
                        .secretHash("prefix-secretHash")
                        .build();
        assertThrows(
                DataIntegrityViolationException.class, () -> apiKeyRepository.saveKey(storedKey));
    }

    @Test
    void testFindClient_whenClientExists_thenReturnClient() {
        Optional<ApiClient> clientOpt1 = apiKeyRepository.findClient("client-1");
        assertTrue(clientOpt1.isPresent());
        ApiClient client1 = clientOpt1.get();
        assertEquals("client-1", client1.name());
        assertEquals(1, client1.id());
    }

    @Test
    void testFindClient_whenClientNotExists_thenReturnEmptyOptional() {
        Optional<ApiClient> clientOpt1 = apiKeyRepository.findClient("client-3");
        assertTrue(clientOpt1.isEmpty());
    }

    @Test
    void testCreateClient_whenClientOK_thenStoreClient() {
        ApiClient client = apiKeyRepository.createClient("test-client-1");
        assertNotNull(client);
        assertNotEquals(0, client.id());
        String clientName =
                jdbcClient
                        .sql("SELECT name FROM clients WHERE id = :id")
                        .param("id", client.id())
                        .query(String.class)
                        .single();
        assertEquals(client.name(), clientName);
    }

    @Test
    void testCreateClient_whenNameIsNull_thenThrow() {
        assertThrows(
                DataIntegrityViolationException.class, () -> apiKeyRepository.createClient(null));
    }

    @Test
    void testCreateClient_whenNameExist_thenThrow() {
        assertThrows(DuplicateKeyException.class, () -> apiKeyRepository.createClient("client-1"));
    }

    private RowKey getKeyByPrefix(String prefix) {
        return jdbcClient
                .sql(
                        """
                        SELECT
                            id, client_id as client, key_prefix as prefix, secret_hash as hash, created_at, revoked_at
                        FROM
                            api_keys
                        WHERE
                            key_prefix = :prefix
                        """)
                .param("prefix", prefix)
                .query(RowKey.class)
                .single();
    }

    private record RowKey(
            long id,
            long client,
            String prefix,
            String hash,
            OffsetDateTime createdAt,
            OffsetDateTime revokedAt) {}
}
