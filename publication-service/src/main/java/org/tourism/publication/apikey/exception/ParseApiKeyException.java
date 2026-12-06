package org.tourism.publication.apikey.exception;

public class ParseApiKeyException extends RuntimeException {
    public ParseApiKeyException(String rawKey) {
        super("Некорректный формат API-ключа: " + rawKey);
    }
}
