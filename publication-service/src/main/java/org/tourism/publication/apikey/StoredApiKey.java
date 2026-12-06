package org.tourism.publication.apikey;

import java.time.OffsetDateTime;
import lombok.Builder;

/**
 * Представление ключа для хранения. Именно с ним работает репозиторий.
 *
 * @param id
 * @param clientId
 * @param prefix
 * @param secretHash
 * @param createdAt
 * @param revokedAt
 * @param lastUsedAt
 */
@Builder
public record StoredApiKey(
        long id,
        long clientId,
        String prefix,
        String secretHash,
        OffsetDateTime createdAt,
        OffsetDateTime revokedAt,
        OffsetDateTime lastUsedAt) {}
