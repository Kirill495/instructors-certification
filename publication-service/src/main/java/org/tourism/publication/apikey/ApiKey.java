package org.tourism.publication.apikey;

/**
 * Ключ в том виде, в которому его можно предъявить. Один и тот же тип подходит и генератору при
 * выдаче, и парсеру при проверке запроса
 */
public record ApiKey(String prefix, String secret) {
    @Override
    public String toString() {
        return prefix + "." + secret;
    }
}
