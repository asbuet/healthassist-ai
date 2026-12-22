package com.healthassist.ai.tool;

import com.healthassist.ai.service.BenefitCalculationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class InsuranceTools {

    private static final Logger log =
            LoggerFactory.getLogger(InsuranceTools.class);

    private final BenefitCalculationService calculationService;

    public InsuranceTools(
            BenefitCalculationService calculationService) {

        this.calculationService = calculationService;
    }

    @Tool(description = """
            Calculate the remaining annual health insurance
            benefit using the annual limit and the amount
            already reimbursed.

            Use only amounts explicitly provided by the user.
            Do not invent missing amounts.
            This calculation does not approve a claim.
            """)
    public String calculateRemainingBenefit(

            @ToolParam(description =
                    "Annual benefit limit in Canadian dollars")
            BigDecimal annualLimit,

            @ToolParam(description =
                    "Amount already reimbursed in Canadian dollars")
            BigDecimal amountUsed) {

        log.info("Tool invoked: calculateRemainingBenefit");

        try {
            BigDecimal remaining =
                    calculationService.calculateRemainingBenefit(
                            annualLimit, amountUsed);

            return "Remaining benefit: CAD "
                    + remaining.toPlainString();

        } catch (IllegalArgumentException ex) {
            return "Calculation rejected: " + ex.getMessage();
        }
    }

    @Tool(description = """
        Calculate estimated insurance reimbursement
        using the eligible expense, reimbursement percentage
        and remaining annual benefit.

        The reimbursement is capped at the remaining
        annual benefit.

        Do not invent missing parameters.
        This tool does not approve claims.
        """)
    public String calculateReimbursement(

            @ToolParam(description =
                    "Eligible expense in Canadian dollars")
            BigDecimal eligibleExpense,

            @ToolParam(description =
                    "Reimbursement percentage between 0 and 100")
            BigDecimal reimbursementPercentage,

            @ToolParam(description =
                    "Remaining annual benefit in Canadian dollars")
            BigDecimal remainingAnnualBenefit) {

        log.info("Tool invoked: calculateReimbursement");

        try {
            BigDecimal reimbursement =
                    calculationService.calculateReimbursement(
                            eligibleExpense,
                            reimbursementPercentage,
                            remainingAnnualBenefit);

            return "Estimated reimbursement: CAD "
                    + reimbursement.toPlainString();

        } catch (IllegalArgumentException ex) {
            return "Calculation rejected: " + ex.getMessage();
        }
    }

    @Tool(description = """
        Calculate the out-of-pocket expense by subtracting
        the reimbursement from the total expense.

        Use amounts supplied by the user or successfully
        calculated by another tool in the current request.

        Do not invent missing amounts.
        """)
    public String calculateOutOfPocketExpense(

            @ToolParam(description =
                    "Total expense in Canadian dollars")
            BigDecimal totalExpense,

            @ToolParam(description =
                    "Reimbursement in Canadian dollars")
            BigDecimal reimbursement) {

        log.info("Tool invoked: calculateOutOfPocketExpense");

        try {
            BigDecimal result =
                    calculationService.calculateOutOfPocketExpense(
                            totalExpense,
                            reimbursement);

            return "Out-of-pocket expense: CAD "
                    + result.toPlainString();

        } catch (IllegalArgumentException ex) {
            return "Calculation rejected: " + ex.getMessage();
        }
    }
}