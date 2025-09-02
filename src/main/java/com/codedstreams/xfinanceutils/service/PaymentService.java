package com.codedstreams.xfinanceutils.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Slf4j
public class PaymentService {

    @Async
    public void processPayment(Long userId, String planName, BigDecimal amount) {
        log.info("PAYMENT: Processing payment for user ID: {}, plan: {}, amount: ${}",
                userId, planName, amount);

        try {
            // Simulate payment processing
            Thread.sleep(2000);

            // Simulate payment success/failure (90% success rate)
            boolean success = Math.random() < 0.9;

            if (success) {
                log.info("PAYMENT: Payment processed successfully for user ID: {}, transaction ID: TXN-{}",
                        userId, System.currentTimeMillis());
            } else {
                log.error("PAYMENT: Payment failed for user ID: {}, reason: Card declined", userId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("PAYMENT: Payment processing interrupted for user ID: {}", userId);
        }
    }

    public void refundPayment(String transactionId, BigDecimal amount) {
        log.info("PAYMENT: Refund initiated for transaction: {}, amount: ${}", transactionId, amount);
    }
}
