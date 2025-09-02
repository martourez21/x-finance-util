package com.codedstreams.xfinanceutils.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "billing_cycle_days", nullable = false)
    private Integer billingCycleDays;

    @Column(name = "requests_per_minute", nullable = false)
    private Integer requestsPerMinute;

    @Column(name = "requests_per_hour", nullable = false)
    private Integer requestsPerHour;

    @Column(name = "requests_per_day", nullable = false)
    private Integer requestsPerDay;

    @Column(name = "requests_per_month", nullable = false)
    private Integer requestsPerMonth;

    @Column(nullable = false)
    private Boolean active = true;
}
