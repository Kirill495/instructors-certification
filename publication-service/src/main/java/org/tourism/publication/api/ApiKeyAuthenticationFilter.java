package org.tourism.publication.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.tourism.publication.apikey.ApiKeyService;

@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private final ApiKeyService apiKeyService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");
        if (Strings.isBlank(authorization)) {
            filterChain.doFilter(request, response);
        } else {
            if (authorization.length() > BEARER_PREFIX.length()
                    && authorization.regionMatches(
                            true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {

                String rawKey = authorization.substring(7);
                Optional<Long> clientIdOpt = apiKeyService.findClientIdByApiKey(rawKey);
                if (clientIdOpt.isPresent()) {
                    var authentication =
                            UsernamePasswordAuthenticationToken.authenticated(
                                    clientIdOpt.get(), null, List.of());
                    var context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(authentication);
                    SecurityContextHolder.setContext(context);
                    filterChain.doFilter(request, response);
                } else {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                }
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }
        }
    }
}
