package com.codedstreams.xfinanceutils.service;

import com.codedstreams.xfinanceutils.entity.User;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitService {

    private final NotificationService notificationService;
    private final ConcurrentHashMap<String, Bucket> cache = new ConcurrentHashMap<>();

    public boolean isAllowed(User user, String endpoint) {
        String key = user.getId() + ":" + getRateLimitType(endpoint);
        Bucket bucket = cache.computeIfAbsent(key, k -> createBucket(user, endpoint));

        boolean allowed = bucket.tryConsume(1);

        if (!allowed) {
            log.warn("Rate limit exceeded for user: {} on endpoint: {}", user.getEmail(), endpoint);
            notificationService.sendRateLimitWarning(user, endpoint);
        }

        return allowed;
    }

    private Bucket createBucket(User user, String endpoint) {
        Bandwidth limit = switch (getRateLimitType(endpoint)) {
            case "MINUTE" -> Bandwidth.classic(
                    user.getPlan().getRequestsPerMinute(),
                    Refill.intervally(user.getPlan().getRequestsPerMinute(), Duration.ofMinutes(1))
            );
            case "HOUR" -> Bandwidth.classic(
                    user.getPlan().getRequestsPerHour(),
                    Refill.intervally(user.getPlan().getRequestsPerHour(), Duration.ofHours(1))
            );
            case "DAY" -> Bandwidth.classic(
                    user.getPlan().getRequestsPerDay(),
                    Refill.intervally(user.getPlan().getRequestsPerDay(), Duration.ofDays(1))
            );
            default -> Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1)));
        };

        return Bucket.builder().addLimit(limit).build();
    }

    private String getRateLimitType(String endpoint) {
        // For simplicity, using minute-based rate limiting
        // In production, you might have different rate limits for different endpoints
        return "MINUTE";
    }
}