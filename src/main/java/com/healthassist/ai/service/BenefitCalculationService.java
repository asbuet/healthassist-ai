package com.healthassist.ai.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class BenefitCalculationService {

    public BigDecimal calculateRemainingBenefit(
            BigDecimal annualLimit,
            BigDecimal amountUsed) {

        validateAmount(annualLimit, "Annual limit");
        validateAmount(amountUsed, "Amount used");

        return annualLimit
                .subtract(amountUsed)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.UNNECESSARY);
    }

    private void validateAmount(
            BigDecimal amount,
            String fieldName) {

        if (amount == null) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be null");
        }

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be negative");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed two decimal places");
        }
    }

    public BigDecimal calculateReimbursement(
            BigDecimal eligibleExpense,
            BigDecimal reimbursementPercentage,
            BigDecimal remainingAnnualBenefit) {

        validateAmount(eligibleExpense, "Eligible expense");
        validateAmount(reimbursementPercentage, "Reimbursement percentage");
        validateAmount(remainingAnnualBenefit, "Remaining annual benefit");

        if (reimbursementPercentage.compareTo(
                new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Reimbursement percentage cannot exceed 100");
        }

        BigDecimal reimbursement = eligibleExpense
                .multiply(reimbursementPercentage)
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);

        return reimbursement
                .min(remainingAnnualBenefit)
                .setScale(2, RoundingMode.UNNECESSARY);
    }

    public BigDecimal calculateOutOfPocketExpense(
            BigDecimal totalExpense,
            BigDecimal reimbursement) {

        validateAmount(totalExpense, "Total expense");
        validateAmount(reimbursement, "Reimbursement");

        if (reimbursement.compareTo(totalExpense) > 0) {

            throw new IllegalArgumentException(
                    "Reimbursement cannot exceed total expense");
        }

        return totalExpense
                .subtract(reimbursement)
                .setScale(2, RoundingMode.UNNECESSARY);
    }
}