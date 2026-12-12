package org.tourism.publication.apikey;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.tourism.publication.apikey.exception.ApiKeyByPrefixNotFoundException;
import org.tourism.publication.apikey.exception.ApiKeyWithPrefixAlreadyRevoked;
import org.tourism.publication.apikey.exception.ParseApiKeyException;

@Service
@Transactional
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyGenerator apiKeyGenerator;
    private final ApiKeyRepository repository;

    @Retryable
    public String issueApiKey(String clientName) {
        ApiKey key = apiKeyGenerator.generate();
        ApiClient client = resolveClient(clientName);

        StoredApiKey dto =
                StoredApiKey.builder()
                        .clientId(client.id())
                        .prefix(key.prefix())
                        .secretHash(hashSecret(key.secret()))
                        .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
                        .build();
        repository.saveKey(dto);
        return key.toString();
    }

    public void revokeKey(String rawKey, ZonedDateTime timeStamp) {
        ApiKey apiKey = parseKey(rawKey);
        if (isKeyPersisted(apiKey)) {
            repository.revokeAPIKey(apiKey.prefix(), timeStamp);
        }
    }

    @Transactional
    public void revokeKeyByPrefix(String prefix, ZonedDateTime timeStamp) {
        repository
                .findByPrefix(prefix)
                .ifPresentOrElse(
                        key -> {
                            if (Objects.isNull(key.revokedAt())) {
                                repository.revokeAPIKey(prefix, timeStamp);
                            } else {
                                throw new ApiKeyWithPrefixAlreadyRevoked(prefix);
                            }
                        },
                        () -> {
                            throw new ApiKeyByPrefixNotFoundException(prefix);
                        });
    }

    @Transactional(readOnly = true)
    public boolean isKeyValid(String rawKey) {
        return parseRawKey(rawKey).map(this::isKeyPersisted).orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<Long> findClientIdByApiKey(String rawKey) {
        return parseRawKey(rawKey).flatMap(this::findActive).map(StoredApiKey::clientId);
    }

    private ApiClient resolveClient(String clientName) {
        return repository
                .findClient(clientName)
                .orElseGet(() -> repository.createClient(clientName));
    }

    private ApiKey parseKey(String rawKey) {
        return parseRawKey(rawKey).orElseThrow(() -> new ParseApiKeyException(rawKey));
    }

    private Optional<StoredApiKey> findActive(ApiKey key) {
        return repository
                .findByPrefix(key.prefix())
                .filter(
                        storedKey ->
                                Objects.isNull(storedKey.revokedAt())
                                        && hashSecret(key.secret()).equals(storedKey.secretHash()));
    }

    private boolean isKeyPersisted(ApiKey key) {
        return findActive(key).isPresent();
    }

    private static Optional<ApiKey> parseRawKey(String rawKey) {
        if (!StringUtils.hasText(rawKey)) {
            return Optional.empty();
        }
        int dotIndex = rawKey.indexOf('.');
        if (dotIndex <= 0 || dotIndex == rawKey.length() - 1) {
            return Optional.empty();
        }

        return Optional.of(
                new ApiKey(rawKey.substring(0, dotIndex), rawKey.substring(dotIndex + 1)));
    }

    private static String hashSecret(String secret) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(secret.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }
}
