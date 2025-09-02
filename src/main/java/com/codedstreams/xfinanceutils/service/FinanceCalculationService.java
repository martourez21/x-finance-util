package com.codedstreams.xfinanceutils.service;

import com.codedstreams.xfinanceutils.dto.request.CompoundInterestRequest;
import com.codedstreams.xfinanceutils.dto.request.InvestmentReturnsRequest;
import com.codedstreams.xfinanceutils.dto.request.LoanCalculationRequest;
import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.dto.response.CompoundInterestResponse;
import com.codedstreams.xfinanceutils.dto.response.InvestmentReturnsResponse;
import com.codedstreams.xfinanceutils.dto.response.LoanCalculationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@Slf4j
public class FinanceCalculationService {

    private static final MathContext MC = new MathContext(10, RoundingMode.HALF_UP);

    public ApiResponse<CompoundInterestResponse> calculateCompoundInterest(CompoundInterestRequest request) {
        log.info("Calculating compound interest for principal: {}", request.getPrincipal());

        BigDecimal principal = request.getPrincipal();
        BigDecimal rate = request.getAnnualRate().divide(new BigDecimal("100"), MC); // annual rate as decimal
        BigDecimal n = new BigDecimal(request.getCompoundingFrequency());           // compounding frequency
        BigDecimal t = new BigDecimal(request.getYears());                            // number of years

        // rate per compounding period
        BigDecimal ratePerPeriod = rate.divide(n, 10, RoundingMode.HALF_UP);
        BigDecimal base = BigDecimal.ONE.add(ratePerPeriod);

        // exponent = n * t (can be fractional)
        double exponent = n.multiply(t).doubleValue();

        // Compute compound factor using Math.pow (supports fractional exponents)
        double compoundFactorDouble = Math.pow(base.doubleValue(), exponent);
        BigDecimal compoundFactor = new BigDecimal(compoundFactorDouble, MC);

        // final amount = principal * compound factor
        BigDecimal finalAmount = principal.multiply(compoundFactor, MC);
        BigDecimal totalInterest = finalAmount.subtract(principal);

        CompoundInterestResponse response = CompoundInterestResponse.builder()
                .finalAmount(finalAmount.setScale(2, RoundingMode.HALF_UP))
                .totalInterest(totalInterest.setScale(2, RoundingMode.HALF_UP))
                .principal(principal.setScale(2, RoundingMode.HALF_UP))
                .annualRate(request.getAnnualRate())
                .years(request.getYears())
                .compoundingFrequency(request.getCompoundingFrequency())
                .build();

        log.info("Compound interest calculated: Final amount = {}", finalAmount);

        return ApiResponse.<CompoundInterestResponse>builder()
                .success(true)
                .message("Compound interest calculated successfully")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public ApiResponse<LoanCalculationResponse> calculateLoanPayment(LoanCalculationRequest request) {
        log.info("Calculating loan payment for amount: {}", request.getLoanAmount());

        BigDecimal loanAmount = request.getLoanAmount();
        BigDecimal annualRate = request.getAnnualRate().divide(new BigDecimal(100), MC);
        BigDecimal monthlyRate = annualRate.divide(new BigDecimal(12), MC);
        BigDecimal numberOfPayments = new BigDecimal(request.getTermYears() * 12);

        // M = P * [r(1+r)^n] / [(1+r)^n - 1]
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal compound = onePlusRate.pow(numberOfPayments.intValue(), MC);

        BigDecimal numerator = monthlyRate.multiply(compound, MC);
        BigDecimal denominator = compound.subtract(BigDecimal.ONE);

        BigDecimal monthlyPayment = loanAmount.multiply(numerator.divide(denominator, MC), MC);
        BigDecimal totalAmount = monthlyPayment.multiply(numberOfPayments, MC);
        BigDecimal totalInterest = totalAmount.subtract(loanAmount);

        LoanCalculationResponse response = LoanCalculationResponse.builder()
                .monthlyPayment(monthlyPayment.setScale(2, RoundingMode.HALF_UP))
                .totalInterest(totalInterest.setScale(2, RoundingMode.HALF_UP))
                .totalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP))
                .loanAmount(loanAmount)
                .annualRate(request.getAnnualRate())
                .termYears(request.getTermYears())
                .build();

        log.info("Loan payment calculated: Monthly payment = {}", monthlyPayment);

        return ApiResponse.<LoanCalculationResponse>builder()
                .success(true)
                .message("Loan payment calculated successfully")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public ApiResponse<InvestmentReturnsResponse> calculateInvestmentReturns(InvestmentReturnsRequest request) {
        log.info("Calculating investment returns for initial: {}", request.getInitialInvestment());

        BigDecimal initialInvestment = request.getInitialInvestment();
        BigDecimal monthlyContribution = request.getMonthlyContribution();
        BigDecimal annualReturn = request.getExpectedAnnualReturn().divide(new BigDecimal(100), MC);
        BigDecimal monthlyReturn = annualReturn.divide(new BigDecimal(12), MC);
        int totalMonths = request.getYears() * 12;

        // Future value of initial investment
        BigDecimal onePlusReturn = BigDecimal.ONE.add(monthlyReturn);
        BigDecimal futureValueInitial = initialInvestment.multiply(
                onePlusReturn.pow(totalMonths, MC), MC);

        // Future value of monthly contributions (annuity)
        BigDecimal futureValueContributions = BigDecimal.ZERO;
        if (monthlyContribution.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal compound = onePlusReturn.pow(totalMonths, MC);
            BigDecimal numerator = compound.subtract(BigDecimal.ONE);
            futureValueContributions = monthlyContribution.multiply(
                    numerator.divide(monthlyReturn, MC), MC);
        }

        BigDecimal finalValue = futureValueInitial.add(futureValueContributions);
        BigDecimal totalContributions = initialInvestment.add(
                monthlyContribution.multiply(new BigDecimal(totalMonths), MC));
        BigDecimal totalReturns = finalValue.subtract(totalContributions);

        InvestmentReturnsResponse response = InvestmentReturnsResponse.builder()
                .finalValue(finalValue.setScale(2, RoundingMode.HALF_UP))
                .totalContributions(totalContributions.setScale(2, RoundingMode.HALF_UP))
                .totalReturns(totalReturns.setScale(2, RoundingMode.HALF_UP))
                .initialInvestment(initialInvestment)
                .monthlyContribution(monthlyContribution)
                .expectedAnnualReturn(request.getExpectedAnnualReturn())
                .years(request.getYears())
                .build();

        log.info("Investment returns calculated: Final value = {}", finalValue);

        return ApiResponse.<InvestmentReturnsResponse>builder()
                .success(true)
                .message("Investment returns calculated successfully")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
