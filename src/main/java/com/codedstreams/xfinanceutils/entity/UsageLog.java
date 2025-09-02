package com.codedstreams.xfinanceutils.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "usage_logs")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class UsageLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    private ApiKey apiKey;

    private String endpoint;
    private LocalDateTime timestamp;
    private boolean success;
}
