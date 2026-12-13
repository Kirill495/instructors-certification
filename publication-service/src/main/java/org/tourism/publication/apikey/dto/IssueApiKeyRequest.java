package org.tourism.publication.apikey.dto;

import jakarta.validation.constraints.NotBlank;

public record IssueApiKeyRequest(
        @NotBlank(message = "client name не должно быть пустым") String clientName) {}
