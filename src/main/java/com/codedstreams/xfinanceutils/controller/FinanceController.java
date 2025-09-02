package com.codedstreams.xfinanceutils.controller;

import com.codedstreams.xfinanceutils.dto.request.CompoundInterestRequest;
import com.codedstreams.xfinanceutils.dto.request.InvestmentReturnsRequest;
import com.codedstreams.xfinanceutils.dto.request.LoanCalculationRequest;
import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.dto.response.CompoundInterestResponse;
import com.codedstreams.xfinanceutils.dto.response.InvestmentReturnsResponse;
import com.codedstreams.xfinanceutils.dto.response.LoanCalculationResponse;
import com.codedstreams.xfinanceutils.entity.ApiKey;
import com.codedstreams.xfinanceutils.entity.User;
import com.codedstreams.xfinanceutils.service.ApiUsageService;
import com.codedstreams.xfinanceutils.service.FinanceCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/finance")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Financial Calculations", description = "Financial calculation APIs")
@SecurityRequirement(name = "apiKey")
public class FinanceController {

    private final FinanceCalculationService financeService;
    private final ApiUsageService apiUsageService;

    @PostMapping("/compound-interest")
    @Operation(summary = "Calculate Compound Interest",
            description = "Calculate compound interest for given principal, rate, and time period")
    public ResponseEntity<ApiResponse<CompoundInterestResponse>> calculateCompoundInterest(
            @Valid @RequestBody CompoundInterestRequest request,
            HttpServletRequest httpRequest) {

        long startTime = System.currentTimeMillis();
        ApiResponse<CompoundInterestResponse> response = financeService.calculateCompoundInterest(request);

        // Record usage
        recordApiUsage(httpRequest, 200, System.currentTimeMillis() - startTime);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/loan-calculation")
    @Operation(summary = "Calculate Loan Payment",
            description = "Calculate monthly loan payment for given amount, rate, and term")
    public ResponseEntity<ApiResponse<LoanCalculationResponse>> calculateLoanPayment(
            @Valid @RequestBody LoanCalculationRequest request,
            HttpServletRequest httpRequest) {

        long startTime = System.currentTimeMillis();
        ApiResponse<LoanCalculationResponse> response = financeService.calculateLoanPayment(request);

        recordApiUsage(httpRequest, 200, System.currentTimeMillis() - startTime);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/investment-returns")
    @Operation(summary = "Calculate Investment Returns",
            description = "Calculate future value of investment with regular contributions")
    public ResponseEntity<ApiResponse<InvestmentReturnsResponse>> calculateInvestmentReturns(
            @Valid @RequestBody InvestmentReturnsRequest request,
            HttpServletRequest httpRequest) {

        long startTime = System.currentTimeMillis();
        ApiResponse<InvestmentReturnsResponse> response = financeService.calculateInvestmentReturns(request);

        recordApiUsage(httpRequest, 200, System.currentTimeMillis() - startTime);

        return ResponseEntity.ok(response);
    }

    private void recordApiUsage(HttpServletRequest request, int responseStatus, long responseTime) {
        User user = (User) request.getAttribute("authenticatedUser");
        ApiKey apiKey = (ApiKey) request.getAttribute("authenticatedApiKey");

        if (user != null && apiKey != null) {
            apiUsageService.recordApiUsage(user, apiKey, request, responseStatus, responseTime);
        }
    }
}