package com.codedstreams.xfinanceutils.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CompoundInterestResponse {
    private BigDecimal finalAmount;
    private BigDecimal totalInterest;
    private BigDecimal principal;
    private BigDecimal annualRate;
    private Integer years;
    private Integer compoundingFrequency;
}
