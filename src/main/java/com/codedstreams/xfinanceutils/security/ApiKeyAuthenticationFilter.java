package com.codedstreams.xfinanceutils.security;

import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.entity.ApiKey;
import com.codedstreams.xfinanceutils.entity.User;
import com.codedstreams.xfinanceutils.service.ApiKeyService;
import com.codedstreams.xfinanceutils.service.ApiUsageService;
import com.codedstreams.xfinanceutils.service.RateLimitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyService apiKeyService;
    private final RateLimitService rateLimitService;
    private final ApiUsageService apiUsageService;
    private final ObjectMapper objectMapper;

//    @Value("${server.servlet.context-path}")
//    private String contextPath;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        // Skip authentication for public endpoints
        if (isPublicEndpoint(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Check if this is a finance API endpoint that requires API key
        if (isFinanceApiEndpoint(requestPath)) {
            if (!authenticateApiKey(request, response)) {
                return; // Authentication failed, response already sent
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean authenticateApiKey(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String apiKey = request.getHeader("X-API-Key");
        String apiSecret = request.getHeader("X-API-Secret");

        if (apiKey == null || apiSecret == null) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "API Key and Secret required");
            return false;
        }

        ApiKey validatedKey = apiKeyService.validateApiKey(apiKey, apiSecret);
        if (validatedKey == null) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Invalid API credentials");
            return false;
        }

        User user = validatedKey.getUser();

        // Check rate limits
        if (!rateLimitService.isAllowed(user, request.getRequestURI())) {
            sendErrorResponse(response, HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded");
            return false;
        }

        // Store user and API key in request attributes
        request.setAttribute("authenticatedUser", user);
        request.setAttribute("authenticatedApiKey", validatedKey);

        // ✅ Set Spring Security context so request is authenticated
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(user, null, java.util.Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);

        return true;
    }

    private boolean isPublicEndpoint(String path) {
        return path.equals("/swagger-ui.html") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-resources") ||
                path.startsWith("/webjars") ||
                path.startsWith("/api/v1/auth/") ||
                path.startsWith("/api/v1/plans") ||
                path.startsWith("/h2-console") ||
                path.equals("/health");
    }

    private boolean isFinanceApiEndpoint(String path) {
        return path.startsWith("/api/v1/finance/");
    }

    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ApiResponse<Object> errorResponse = ApiResponse.builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
