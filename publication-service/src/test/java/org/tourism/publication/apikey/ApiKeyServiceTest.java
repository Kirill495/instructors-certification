package org.tourism.publication.apikey;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

    // SHA-256 от строки "secret" в UTF-8.
    private static final String SECRET_SHA256 =
            "2bb80d537b1da3e38bd30361aa855686bde0eacd7162fef6a25fe97bf527a25b";
    private static final String PREFIX = "prefix";
    private static final String SECRET = "secret";
    private static final long CLIENT_ID = 1;

    @Mock ApiKeyRepository apiKeyRepository;
    @Mock ApiKeyGenerator apiKeyGenerator;
    @InjectMocks ApiKeyService apiKeyService;

    @Test
    void testIssueApiKey_whenClientExists_thenReturnsKeyAndStoresHash() {
        String clientName = "client";
        ApiClient client = new ApiClient(CLIENT_ID, clientName);
        ApiKey apiKey = new ApiKey(PREFIX, SECRET);
        when(apiKeyGenerator.generate()).thenReturn(apiKey);
        when(apiKeyRepository.findClient(clientName)).thenReturn(Optional.of(client));

        String apiKeyResult = apiKeyService.issueApiKey(clientName);

        ArgumentCaptor<StoredApiKey> captor = ArgumentCaptor.captor();
        assertEquals(PREFIX + "." + SECRET, apiKeyResult);
        verify(apiKeyRepository).saveKey(captor.capture());

        StoredApiKey savedKey = captor.getValue();
        assertEquals(SECRET_SHA256, savedKey.secretHash());
        assertEquals(PREFIX, savedKey.prefix());
        assertEquals(CLIENT_ID, savedKey.clientId());
    }

    @Test
    void testRevokeKey_whenKeyExists_thenUpdateRevokedAt() {
        String rawKey = PREFIX + "." + SECRET;

        StoredApiKey dto = buildKey();
        ZonedDateTime revokedAt =
                ZonedDateTime.of(
                        LocalDate.of(2026, Month.AUGUST, 1), LocalTime.MIN, ZoneOffset.UTC);
        when(apiKeyRepository.findByPrefix(PREFIX)).thenReturn(Optional.of(dto));

        apiKeyService.revokeKey(rawKey, revokedAt);

        verify(apiKeyRepository).findByPrefix(PREFIX);
        verify(apiKeyRepository).revokeAPIKey(PREFIX, revokedAt);
    }

    @Test
    void testRevokeKey_whenKeyNotExists_thenRevokedAtNotUpdated() {
        String rawKey = PREFIX + "." + SECRET;

        ZonedDateTime revokedAt =
                ZonedDateTime.of(
                        LocalDate.of(2026, Month.AUGUST, 1), LocalTime.MIN, ZoneOffset.UTC);
        when(apiKeyRepository.findByPrefix(PREFIX)).thenReturn(Optional.empty());

        apiKeyService.revokeKey(rawKey, revokedAt);

        verify(apiKeyRepository).findByPrefix(PREFIX);
        verify(apiKeyRepository, never()).revokeAPIKey(PREFIX, revokedAt);
    }

    @Test
    void testIsKeyValid_whenKeyExists_thenReturnTrue() {
        String rawKey = PREFIX + "." + SECRET;
        StoredApiKey dto = buildKey();
        when(apiKeyRepository.findByPrefix(PREFIX)).thenReturn(Optional.of(dto));

        boolean result = apiKeyService.isKeyValid(rawKey);

        assertTrue(result);
        verify(apiKeyRepository).findByPrefix(PREFIX);
    }

    @Test
    void testIsKeyValid_whenKeyIsRevoked_thenReturnFalse() {
        String rawKey = PREFIX + "." + SECRET;
        StoredApiKey dto = buildRevokedKey();
        when(apiKeyRepository.findByPrefix(PREFIX)).thenReturn(Optional.of(dto));

        boolean result = apiKeyService.isKeyValid(rawKey);

        assertFalse(result);
        verify(apiKeyRepository).findByPrefix(PREFIX);
    }

    @Test
    void testIsKeyValid_whenKeyHasIncorrectStructure_thenReturnFalse() {
        boolean result = apiKeyService.isKeyValid(PREFIX);

        assertFalse(result);
        verify(apiKeyRepository, never()).findByPrefix(PREFIX);
    }

    @Test
    void testIsKeyValid_whenKeyIsBlank_thenReturnFalse() {
        String rawKey = "";
        boolean result = apiKeyService.isKeyValid(rawKey);

        assertFalse(result);
        verify(apiKeyRepository, never()).findByPrefix(PREFIX);
    }

    @Test
    void testIsKeyValid_whenSecretIsEmpty_thenReturnFalse() {
        String rawKey = PREFIX + ".";
        boolean result = apiKeyService.isKeyValid(rawKey);

        assertFalse(result);
        verify(apiKeyRepository, never()).findByPrefix(PREFIX);
    }

    @Test
    void testFindClientIdByApiKey_whenExistsRevokedKey_thenReturnEmptyOpt() {
        String rawKey = PREFIX + "." + SECRET;
        StoredApiKey revokedKey = buildRevokedKey();
        when(apiKeyRepository.findByPrefix(PREFIX)).thenReturn(Optional.ofNullable(revokedKey));
        Optional<Long> clientIdOpt = apiKeyService.findClientIdByApiKey(rawKey);
        assertTrue(clientIdOpt.isEmpty());
    }

    private static StoredApiKey buildKey() {
        OffsetDateTime createdAt =
                OffsetDateTime.of(
                        LocalDate.of(2026, Month.JANUARY, 1), LocalTime.MIN, ZoneOffset.UTC);
        return StoredApiKey.builder()
                .id(1)
                .clientId(CLIENT_ID)
                .prefix(PREFIX)
                .secretHash(SECRET_SHA256)
                .createdAt(createdAt)
                .build();
    }

    private static StoredApiKey buildRevokedKey() {
        OffsetDateTime createdAt =
                OffsetDateTime.of(
                        LocalDate.of(2026, Month.JANUARY, 1), LocalTime.MIN, ZoneOffset.UTC);
        OffsetDateTime revokedAt =
                OffsetDateTime.of(
                        LocalDate.of(2026, Month.DECEMBER, 1), LocalTime.MIN, ZoneOffset.UTC);
        return StoredApiKey.builder()
                .id(1)
                .clientId(CLIENT_ID)
                .prefix(PREFIX)
                .secretHash(SECRET_SHA256)
                .createdAt(createdAt)
                .revokedAt(revokedAt)
                .build();
    }
}
