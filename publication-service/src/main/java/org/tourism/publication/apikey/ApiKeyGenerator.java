package org.tourism.publication.apikey;

import java.security.SecureRandom;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApiKeyGenerator {
    private static final int PREFIX_BYTES_LENGTH = 9;
    private static final int SECRET_BYTES_LENGTH = 32;

    private final SecureRandom secureRandom;

    public ApiKey generate() {
        return new ApiKey(
                generateUrlToken(PREFIX_BYTES_LENGTH), generateUrlToken(SECRET_BYTES_LENGTH));
    }

    private String generateUrlToken(int byteCount) {
        byte[] bytes = new byte[byteCount];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
