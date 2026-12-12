package org.tourism.publication.apikey;

import jakarta.validation.Valid;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.tourism.publication.apikey.dto.ApiKeyResponse;
import org.tourism.publication.apikey.dto.IssueApiKeyRequest;
import org.tourism.publication.apikey.dto.RevokeApiKeyByPrefixRequest;

@RestController
@RequestMapping("/api/v1/admin/api-keys")
@RequiredArgsConstructor
public class AdminApiController {

    private final ApiKeyService apiKeyService;

    @PostMapping
    public ResponseEntity<ApiKeyResponse> issueKey(@RequestBody @Valid IssueApiKeyRequest request) {
        String key = apiKeyService.issueApiKey(request.clientName().trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiKeyResponse(key));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeKey(@RequestBody @Validated RevokeApiKeyByPrefixRequest request) {
        String prefix = request.prefix().trim();
        apiKeyService.revokeKeyByPrefix(prefix, ZonedDateTime.now(ZoneOffset.UTC));
    }
}
