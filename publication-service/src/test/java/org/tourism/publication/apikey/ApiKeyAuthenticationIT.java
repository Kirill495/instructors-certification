package org.tourism.publication.apikey;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Sql("/test-data.sql")
@SpringBootTest(
        properties = {
            "spring.kafka.admin.auto-create=false",
            "spring.kafka.listener.auto-startup=false"
        })
@Testcontainers
@AutoConfigureMockMvc
public class ApiKeyAuthenticationIT {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired ApiKeyService apiKeyService;
    @Autowired MockMvc mockMvc;

    @Test
    void testGetProtocolByNumber_whenIssuedKeyIsRevoked_thenAccessChangesFromOkToUnauthorized()
            throws Exception {
        String rawKey = apiKeyService.issueApiKey("client-1");
        mockMvc.perform(get("/api/v1/protocols/15").header("Authorization", "Bearer " + rawKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value("15"));
        // отзываем ключ
        apiKeyService.revokeKey(rawKey, ZonedDateTime.now(ZoneOffset.UTC));
        // повторяем запрос и получаем 401
        mockMvc.perform(get("/api/v1/protocols/15").header("Authorization", "Bearer " + rawKey))
                .andExpect(status().isUnauthorized());
    }
}
