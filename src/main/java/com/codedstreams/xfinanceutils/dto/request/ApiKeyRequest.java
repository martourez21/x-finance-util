package com.codedstreams.xfinanceutils.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApiKeyRequest {
    @NotBlank(message = "Key name is required")
    private String keyName;

    private String description;
}
