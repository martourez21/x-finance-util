package com.codedstreams.xfinanceutils.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String companyName;
    private String planName;
    private String status;
    private LocalDateTime createdAt;
}
