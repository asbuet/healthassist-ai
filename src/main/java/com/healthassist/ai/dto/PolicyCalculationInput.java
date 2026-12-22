package com.healthassist.ai.dto;

import java.math.BigDecimal;

public record PolicyCalculationInput(
        String policyId,
        BigDecimal eligibleExpense,
        BigDecimal amountAlreadyReimbursed
) {}