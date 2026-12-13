package org.tourism.publication.apikey.exception;

public class ApiKeyWithPrefixAlreadyRevoked extends RuntimeException {
    public ApiKeyWithPrefixAlreadyRevoked(String prefix) {
        super("Ключ с префиксом " + prefix + " уже был отозван ранее");
    }
}
