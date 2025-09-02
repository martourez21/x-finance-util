package com.codedstreams.xfinanceutils.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class InvestmentReturnsResponse {
    private BigDecimal finalValue;
    private BigDecimal totalContributions;
    private BigDecimal totalReturns;
    private BigDecimal initialInvestment;
    private BigDecimal monthlyContribution;
    private BigDecimal expectedAnnualReturn;
    private Integer years;
}
