package com.codedstreams.xfinanceutils.config;

import com.codedstreams.xfinanceutils.entity.Plan;
import com.codedstreams.xfinanceutils.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final PlanRepository planRepository;

    @Override
    public void run(String... args) throws Exception {
        if (planRepository.count() == 0) {
            initializePlans();
            log.info("Database initialized with default plans");
        }
    }

    private void initializePlans() {
        Plan basicPlan = Plan.builder()
                .name("Basic")
                .description("Perfect for small applications and testing")
                .price(new BigDecimal("9.99"))
                .billingCycleDays(30)
                .requestsPerMinute(10)
                .requestsPerHour(100)
                .requestsPerDay(1000)
                .requestsPerMonth(25000)
                .active(true)
                .build();

        Plan professionalPlan = Plan.builder()
                .name("Professional")
                .description("Ideal for growing businesses and production apps")
                .price(new BigDecimal("49.99"))
                .billingCycleDays(30)
                .requestsPerMinute(50)
                .requestsPerHour(1000)
                .requestsPerDay(10000)
                .requestsPerMonth(250000)
                .active(true)
                .build();

        Plan enterprisePlan = Plan.builder()
                .name("Enterprise")
                .description("For high-volume applications and enterprises")
                .price(new BigDecimal("199.99"))
                .billingCycleDays(30)
                .requestsPerMinute(200)
                .requestsPerHour(5000)
                .requestsPerDay(50000)
                .requestsPerMonth(1000000)
                .active(true)
                .build();

        planRepository.saveAll(Arrays.asList(basicPlan, professionalPlan, enterprisePlan));
    }
}
