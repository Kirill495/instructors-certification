package org.tourism.publication.apikey;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.tourism.publication.apikey.exception.ApiKeyByPrefixNotFoundException;
import org.tourism.publication.apikey.exception.ApiKeyWithPrefixAlreadyRevoked;

@ControllerAdvice(assignableTypes = AdminApiController.class)
public class AdminApiExceptionHandler {

    @ExceptionHandler(ApiKeyByPrefixNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleApiKeyException(ApiKeyByPrefixNotFoundException ignored) {
        // no-op
    }

    @ExceptionHandler(ApiKeyWithPrefixAlreadyRevoked.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void handleKeyAlreadyRevoked(ApiKeyWithPrefixAlreadyRevoked ignored) {
        // no-op
    }
}
