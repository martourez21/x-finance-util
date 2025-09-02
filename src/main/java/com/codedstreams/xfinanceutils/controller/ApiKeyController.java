package com.codedstreams.xfinanceutils.controller;

import com.codedstreams.xfinanceutils.dto.request.ApiKeyRequest;
import com.codedstreams.xfinanceutils.dto.response.ApiKeyResponse;
import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.entity.User;
import com.codedstreams.xfinanceutils.security.UserPrincipal;
import com.codedstreams.xfinanceutils.service.ApiKeyService;
import com.codedstreams.xfinanceutils.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/keys")
@RequiredArgsConstructor
@Tag(name = "API Keys", description = "API key management")
@SecurityRequirement(name = "bearerAuth")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    private final UserService userService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<ApiKeyResponse>> generateApiKey(
            @AuthenticationPrincipal(expression = "id") Long userId,  // use "id" instead of "userId"
            @Valid @RequestBody ApiKeyRequest request) {

        User user = userService.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found for ID: " + userId);
        }

        ApiResponse<ApiKeyResponse> response = apiKeyService.generateApiKey(user, request);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/list")
    @Operation(summary = "List API Keys", description = "Get all active API keys for the authenticated user")
    public ResponseEntity<ApiResponse<List<ApiKeyResponse>>> listApiKeys(
            @AuthenticationPrincipal(expression = "id") Long userId) {

        User user = userService.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found for ID: " + userId);
        }

        List<ApiKeyResponse> keys = apiKeyService.getUserApiKeys(user);

        ApiResponse<List<ApiKeyResponse>> response = ApiResponse.<List<ApiKeyResponse>>builder()
                .success(true)
                .message("API keys retrieved successfully")
                .data(keys)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

}

