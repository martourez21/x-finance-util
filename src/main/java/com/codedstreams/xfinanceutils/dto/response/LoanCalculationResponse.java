package com.codedstreams.xfinanceutils.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class LoanCalculationResponse {
    private BigDecimal monthlyPayment;
    private BigDecimal totalInterest;
    private BigDecimal totalAmount;
    private BigDecimal loanAmount;
    private BigDecimal annualRate;
    private Integer termYears;
}
