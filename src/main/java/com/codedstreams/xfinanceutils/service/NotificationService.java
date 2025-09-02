package com.codedstreams.xfinanceutils.service;

import com.codedstreams.xfinanceutils.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    @Async
    public void sendWelcomeEmail(User user) {
        // Simulate email sending
        log.info("NOTIFICATION: Welcome email sent to {} ({}) for plan: {}",
                user.getEmail(), user.getFirstName() + " " + user.getLastName(), user.getPlan().getName());

        // In production, integrate with email service like SendGrid, AWS SES, etc.
        try {
            Thread.sleep(1000); // Simulate network delay
            log.info("NOTIFICATION: Welcome email delivered successfully to {}", user.getEmail());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("NOTIFICATION: Failed to send welcome email", e);
        }
    }

    @Async
    public void sendRateLimitWarning(User user, String endpoint) {
        log.warn("NOTIFICATION: Rate limit warning sent to {} for endpoint: {}", user.getEmail(), endpoint);
    }

    @Async
    public void sendPlanUpgradeNotification(User user, String reason) {
        log.info("NOTIFICATION: Plan upgrade suggestion sent to {} - Reason: {}", user.getEmail(), reason);
    }
}