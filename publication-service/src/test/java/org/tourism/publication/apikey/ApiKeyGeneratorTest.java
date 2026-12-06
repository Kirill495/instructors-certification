package org.tourism.publication.apikey;

import static org.junit.jupiter.api.Assertions.*;

import java.security.SecureRandom;
import org.junit.jupiter.api.Test;

class ApiKeyGeneratorTest {

    SecureRandom secureRandom = new SecureRandom();
    ApiKeyGenerator generator = new ApiKeyGenerator(secureRandom);

    @Test
    void testGenerate() {
        ApiKey key = generator.generate();

        assertTrue(key.prefix().matches("[A-za-z0-9_-]{12}"), "Некорректный формат префикса");
        assertTrue(key.secret().matches("[A-za-z0-9_-]{43}"), "Некорректный формат секрета");
    }
}
