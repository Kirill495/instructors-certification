package org.tourism.publication.apikey;

import java.security.SecureRandom;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiKeyConfig {
    @Bean
    SecureRandom getSecureRandom() {
        return new SecureRandom();
    }
}
