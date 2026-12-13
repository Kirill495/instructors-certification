package org.tourism.publication.apikey.dto;

import jakarta.validation.constraints.NotBlank;

public record RevokeApiKeyByPrefixRequest(
        @NotBlank(message = "Префикс API-ключа не может быть пустым") String prefix) {}
