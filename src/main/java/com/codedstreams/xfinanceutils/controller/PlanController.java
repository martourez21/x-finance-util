package com.codedstreams.xfinanceutils.controller;

import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.entity.Plan;
import com.codedstreams.xfinanceutils.repository.PlanRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
@Tag(name = "Plans", description = "Subscription plan management")
public class PlanController {

    private final PlanRepository planRepository;

    @GetMapping
    @Operation(summary = "Get all plans", description = "Retrieve all available subscription plans")
    public ResponseEntity<ApiResponse<List<Plan>>> getAllPlans() {
        List<Plan> plans = planRepository.findByActiveTrue();

        ApiResponse<List<Plan>> response = ApiResponse.<List<Plan>>builder()
                .success(true)
                .message("Plans retrieved successfully")
                .data(plans)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }
}
