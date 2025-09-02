package com.codedstreams.xfinanceutils.service;

import com.codedstreams.xfinanceutils.dto.request.ApiKeyRequest;
import com.codedstreams.xfinanceutils.dto.response.ApiKeyResponse;
import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.entity.ApiKey;
import com.codedstreams.xfinanceutils.entity.User;
import com.codedstreams.xfinanceutils.repository.ApiKeyRepository;
import com.codedstreams.xfinanceutils.util.HmacUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final HmacUtils hmacUtils;

    @Transactional
    public ApiResponse<ApiKeyResponse> generateApiKey(User user, ApiKeyRequest request) {
        log.info("Generating API key for user: {}", user.getEmail());

        // Generate unique key ID and secret
        String keyId = "xf_" + UUID.randomUUID().toString().replace("-", "");
        String keySecret = hmacUtils.generateSecureRandomString(64);

        // Create API key
        ApiKey apiKey = ApiKey.builder()
                .keyId(keyId)
                .keySecret(hmacUtils.hashSecret(keySecret))
                .keyName(request.getKeyName())
                .user(user)
                .status(ApiKey.KeyStatus.ACTIVE)
                .expiresAt(LocalDateTime.now().plusYears(1)) // Keys expire after 1 year
                .build();

        ApiKey savedApiKey = apiKeyRepository.save(apiKey);

        ApiKeyResponse response = ApiKeyResponse.builder()
                .keyId(savedApiKey.getKeyId())
                .keySecret(keySecret) // Return plain secret only once
                .keyName(savedApiKey.getKeyName())
                .status(savedApiKey.getStatus().toString())
                .createdAt(savedApiKey.getCreatedAt())
                .expiresAt(savedApiKey.getExpiresAt())
                .build();

        log.info("API key generated successfully: {}", keyId);

        return ApiResponse.<ApiKeyResponse>builder()
                .success(true)
                .message("API key generated successfully")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Transactional
    public ApiKey validateApiKey(String keyId, String keySecret) {
        ApiKey apiKey = apiKeyRepository.findByKeyIdWithUserAndPlan(keyId, ApiKey.KeyStatus.ACTIVE)
                .orElse(null);

        if (apiKey == null || !hmacUtils.verifySecret(keySecret, apiKey.getKeySecret())) {
            return null;
        }

        // Check if key is expired
        if (apiKey.getExpiresAt() != null && apiKey.getExpiresAt().isBefore(LocalDateTime.now())) {
            return null;
        }

        // Update last used timestamp
        apiKey.setLastUsedAt(LocalDateTime.now());
        apiKeyRepository.save(apiKey);

        return apiKey;
    }

    public List<ApiKeyResponse> getUserApiKeys(User user) {
        return apiKeyRepository.findByUserIdAndStatus(user.getId(), ApiKey.KeyStatus.ACTIVE)
                .stream()
                .map(key -> ApiKeyResponse.builder()
                        .keyId(key.getKeyId())
                        .keySecret("***hidden***")
                        .keyName(key.getKeyName())
                        .status(key.getStatus().toString())
                        .createdAt(key.getCreatedAt())
                        .expiresAt(key.getExpiresAt())
                        .build())
                .collect(Collectors.toList());
    }
}
