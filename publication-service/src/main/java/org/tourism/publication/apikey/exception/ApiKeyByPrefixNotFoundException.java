package org.tourism.publication.apikey.exception;

public class ApiKeyByPrefixNotFoundException extends RuntimeException {
    public ApiKeyByPrefixNotFoundException(String prefix) {
        super("Ключ с префиксом не найден: " + prefix);
    }
}
