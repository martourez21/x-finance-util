package com.codedstreams.xfinanceutils.service;

import com.codedstreams.xfinanceutils.entity.ApiKey;
import com.codedstreams.xfinanceutils.entity.ApiUsage;
import com.codedstreams.xfinanceutils.entity.User;
import com.codedstreams.xfinanceutils.repository.ApiUsageRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiUsageService {

    private final ApiUsageRepository apiUsageRepository;

    @Async
    public void recordApiUsage(User user, ApiKey apiKey, HttpServletRequest request,
                               int responseStatus, long responseTime) {
        try {
            ApiUsage usage = ApiUsage.builder()
                    .user(user)
                    .apiKey(apiKey)
                    .endpoint(request.getRequestURI())
                    .httpMethod(request.getMethod())
                    .responseStatus(responseStatus)
                    .responseTimeMs(responseTime)
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .build();

            apiUsageRepository.save(usage);
            log.debug("API usage recorded for user: {}, endpoint: {}", user.getEmail(), request.getRequestURI());
        } catch (Exception e) {
            log.error("Failed to record API usage", e);
        }
    }

    public long getUsageCount(Long userId, LocalDateTime since) {
        return apiUsageRepository.countByUserIdAndTimestampAfter(userId, since);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}