package com.codedstreams.xfinanceutils.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinancialRequestDto {
    @Positive(message = "Principal must be positive")
    private Double principal;

    @Positive(message = "Rate must be positive")
    private Double rate;

    @Positive(message = "Time must be positive")
    private Integer time;

    private List<@NotNull Double> cashFlows;
}
