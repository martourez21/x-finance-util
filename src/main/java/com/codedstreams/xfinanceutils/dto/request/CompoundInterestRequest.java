package com.codedstreams.xfinanceutils.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CompoundInterestRequest {
    @NotNull(message = "Principal amount is required")
    @DecimalMin(value = "0.01", message = "Principal must be greater than 0")
    private BigDecimal principal;

    @NotNull(message = "Annual interest rate is required")
    @DecimalMin(value = "0.0", message = "Interest rate cannot be negative")
    private BigDecimal annualRate;

    @NotNull(message = "Number of years is required")
    @Min(value = 1, message = "Years must be at least 1")
    private Integer years;

    @NotNull(message = "Compounding frequency is required")
    @Min(value = 1, message = "Compounding frequency must be at least 1")
    private Integer compoundingFrequency;
}

