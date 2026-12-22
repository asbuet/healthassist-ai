package com.healthassist.ai.dto;

import java.math.BigDecimal;

public record PolicyTerms(
        String policyId,
        BigDecimal annualLimit,
        BigDecimal reimbursementPercentage
) {}