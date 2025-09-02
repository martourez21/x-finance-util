package com.codedstreams.xfinanceutils.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApiKeyResponse {
    private String keyId;
    private String keySecret;
    private String keyName;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
