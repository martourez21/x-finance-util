package com.codedstreams.xfinanceutils.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvestmentReturnsRequest {
    @NotNull(message = "Initial investment is required")
    @DecimalMin(value = "0.01", message = "Initial investment must be greater than 0")
    private BigDecimal initialInvestment;

    @NotNull(message = "Monthly contribution is required")
    @DecimalMin(value = "0.0", message = "Monthly contribution cannot be negative")
    private BigDecimal monthlyContribution;

    @NotNull(message = "Expected annual return is required")
    @DecimalMin(value = "0.0", message = "Expected return cannot be negative")
    private BigDecimal expectedAnnualReturn;

    @NotNull(message = "Number of years is required")
    @Min(value = 1, message = "Years must be at least 1")
    private Integer years;
}
