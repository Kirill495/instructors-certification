package org.tourism.publication.apikey;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.tourism.publication.api.SecurityConfig;
import org.tourism.publication.apikey.exception.ApiKeyByPrefixNotFoundException;
import org.tourism.publication.apikey.exception.ApiKeyWithPrefixAlreadyRevoked;

@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
@WebMvcTest(AdminApiController.class)
class AdminApiControllerTest {

    private static final String URI_TEMPLATE = "/api/v1/admin/api-keys";

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ApiKeyService apiKeyService;

    @Test
    void testIssueKey_whenAdminUser_thenReturnRawKey() throws Exception {
        String clientName = "client";
        String apiKey = "prefix.secret";
        when(apiKeyService.issueApiKey(clientName)).thenReturn(apiKey);
        mockMvc.perform(
                        post(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(buildIssueKeyBody(clientName)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.apiKey").value("prefix.secret"));
        verify(apiKeyService).issueApiKey(clientName);
    }

    @Test
    @WithMockUser()
    void testIssueKey_whenNonAdminUser_thenReturnForbidden() throws Exception {
        String clientName = "client";
        mockMvc.perform(
                        post(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(buildIssueKeyBody(clientName)))
                .andExpect(status().isForbidden());
        verify(apiKeyService, never()).issueApiKey(clientName);
    }

    @Test
    void testIssueKey_whenClientNameIsEmpty_thenReturnBadRequest() throws Exception {
        mockMvc.perform(
                        post(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(buildIssueKeyBody("")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(apiKeyService);
    }

    @Test
    void testIssueKey_whenBodyIsEmpty_thenReturnBadRequest() throws Exception {
        mockMvc.perform(
                        post(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(""))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(apiKeyService);
    }

    @Test
    void testRevokeKey_whenKeyWithPrefixExistsAndNotRevoked_thenReturnNoContentAndKeyIsRevoked()
            throws Exception {
        String prefix = "api-key-prefix";
        mockMvc.perform(
                        delete(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(buildRevokeKeyBody(prefix)))
                .andExpect(status().isNoContent());
        verify(apiKeyService).revokeKeyByPrefix(eq(prefix), any(ZonedDateTime.class));
    }

    @Test
    void testRevokeKey_whenPrefixIsBlank_thenReturnBadRequest() throws Exception {
        String prefix = "";
        mockMvc.perform(
                        delete(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(buildRevokeKeyBody(prefix)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(apiKeyService);
    }

    @Test
    void testRevokeKey_whenBodyIsEmpty_thenReturnBadRequest() throws Exception {
        mockMvc.perform(
                        delete(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(""))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(apiKeyService);
    }

    @Test
    void testRevokeKey_whenKeyIsAlreadyRevoked_thenReturnConflict() throws Exception {
        String prefix = "api_key_prefix";

        doThrow(ApiKeyWithPrefixAlreadyRevoked.class)
                .when(apiKeyService)
                .revokeKeyByPrefix(eq(prefix), any(ZonedDateTime.class));
        mockMvc.perform(
                        delete(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(buildRevokeKeyBody(prefix)))
                .andExpect(status().isConflict());

        verify(apiKeyService).revokeKeyByPrefix(eq(prefix), any(ZonedDateTime.class));
    }

    @Test
    void testRevokeKey_whenKeyByPrefixNotFound_thenReturnNotFound() throws Exception {
        String prefix = "api_key_prefix";

        doThrow(ApiKeyByPrefixNotFoundException.class)
                .when(apiKeyService)
                .revokeKeyByPrefix(eq(prefix), any(ZonedDateTime.class));
        mockMvc.perform(
                        delete(URI_TEMPLATE)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(buildRevokeKeyBody(prefix)))
                .andExpect(status().isNotFound());

        verify(apiKeyService).revokeKeyByPrefix(eq(prefix), any(ZonedDateTime.class));
    }

    private static String buildRevokeKeyBody(String prefix) {
        return "{\"prefix\":\"" + prefix + "\"}";
    }

    private static String buildIssueKeyBody(String clientName) {
        return "{\"clientName\":\"" + clientName + "\"}";
    }
}
