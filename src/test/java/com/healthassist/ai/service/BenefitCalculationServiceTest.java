package com.healthassist.ai.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BenefitCalculationServiceTest {

    private final BenefitCalculationService service =
            new BenefitCalculationService();

    @Test
    void shouldCalculateReimbursement() {

        BigDecimal result = service.calculateReimbursement(
                new BigDecimal("200"),
                new BigDecimal("80"),
                new BigDecimal("600"));

        assertEquals(new BigDecimal("160.00"), result);
    }

    @Test
    void shouldCapReimbursementAtRemainingBenefit() {

        BigDecimal result = service.calculateReimbursement(
                new BigDecimal("200"),
                new BigDecimal("80"),
                new BigDecimal("100"));

        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    void shouldReturnZeroWhenNoBenefitRemains() {

        BigDecimal result = service.calculateReimbursement(
                new BigDecimal("200"),
                new BigDecimal("80"),
                BigDecimal.ZERO);

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldRoundReimbursementToTwoDecimalPlaces() {

        BigDecimal result = service.calculateReimbursement(
                new BigDecimal("100.01"),
                new BigDecimal("50"),
                new BigDecimal("600"));

        assertEquals(new BigDecimal("50.01"), result);
    }

    @Test
    void shouldRejectPercentageAbove100() {

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateReimbursement(
                        new BigDecimal("200"),
                        new BigDecimal("120"),
                        new BigDecimal("600")));
    }

    @Test
    void shouldCalculateOutOfPocketExpense() {

        BigDecimal result = service.calculateOutOfPocketExpense(
                new BigDecimal("200"),
                new BigDecimal("160"));

        assertEquals(new BigDecimal("40.00"), result);
    }

    @Test
    void shouldRejectReimbursementAboveExpense() {

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateOutOfPocketExpense(
                        new BigDecimal("200"),
                        new BigDecimal("250")));
    }
    @Test
    void shouldCalculateRemainingBenefit() {

        BigDecimal result = service.calculateRemainingBenefit(
                new BigDecimal("600.00"),
                new BigDecimal("350.00"));

        assertEquals(new BigDecimal("250.00"), result);
    }

    @Test
    void shouldReturnZeroWhenBenefitExhausted() {

        BigDecimal result = service.calculateRemainingBenefit(
                new BigDecimal("600.00"),
                new BigDecimal("600.00"));

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldReturnZeroWhenLimitExceeded() {

        BigDecimal result = service.calculateRemainingBenefit(
                new BigDecimal("600.00"),
                new BigDecimal("750.00"));

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldReturnFullBenefitWhenNothingUsed() {

        BigDecimal result = service.calculateRemainingBenefit(
                new BigDecimal("600.00"),
                BigDecimal.ZERO);

        assertEquals(new BigDecimal("600.00"), result);
    }

    @Test
    void shouldHandleDecimalAmounts() {

        BigDecimal result = service.calculateRemainingBenefit(
                new BigDecimal("600.00"),
                new BigDecimal("125.75"));

        assertEquals(new BigDecimal("474.25"), result);
    }

    @Test
    void shouldRejectNegativeAnnualLimit() {

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateRemainingBenefit(
                        new BigDecimal("-600"),
                        new BigDecimal("100")));
    }

    @Test
    void shouldRejectNegativeAmountUsed() {

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateRemainingBenefit(
                        new BigDecimal("600"),
                        new BigDecimal("-100")));
    }

    @Test
    void shouldRejectNullAmount() {

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateRemainingBenefit(
                        null,
                        new BigDecimal("100")));
    }

    @Test
    void shouldRejectInvalidPrecision() {

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateRemainingBenefit(
                        new BigDecimal("600"),
                        new BigDecimal("100.123")));
    }
}