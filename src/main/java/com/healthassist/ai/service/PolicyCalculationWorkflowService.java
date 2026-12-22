package com.healthassist.ai.service;

import com.healthassist.ai.dto.AgentResponse;
import com.healthassist.ai.dto.AgentResponse.WorkflowStatus;
import com.healthassist.ai.dto.IntentClassification.Intent;
import com.healthassist.ai.dto.PolicyCalculationInput;
import com.healthassist.ai.dto.PolicyTerms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PolicyCalculationWorkflowService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    PolicyCalculationWorkflowService.class);

    private final PolicyTermsService policyTermsService;
    private final BenefitCalculationService calculationService;

    public PolicyCalculationWorkflowService(
            PolicyTermsService policyTermsService,
            BenefitCalculationService calculationService) {

        this.policyTermsService = policyTermsService;
        this.calculationService = calculationService;
    }

    public AgentResponse execute(
            PolicyCalculationInput input) {

        log.info("Combined policy calculation workflow started");

        if (input == null
                || input.policyId() == null
                || input.policyId().isBlank()
                || input.eligibleExpense() == null
                || input.amountAlreadyReimbursed() == null) {

            return response(
                    WorkflowStatus.INSUFFICIENT_INFORMATION,
                    "Policy ID, eligible expense and previously "
                            + "reimbursed amount are required.",
                    List.of()
            );
        }

        Optional<PolicyTerms> retrieved =
                policyTermsService.retrievePolicyTerms(
                        input.policyId());

        if (retrieved.isEmpty()) {

            return response(
                    WorkflowStatus.INSUFFICIENT_INFORMATION,
                    "Required policy terms could not be validated.",
                    List.of()
            );
        }

        PolicyTerms terms = retrieved.get();

        log.info("Validated policy terms: {}", terms.policyId());

        try {

            BigDecimal remainingBenefit =
                    calculationService.calculateRemainingBenefit(
                            terms.annualLimit(),
                            input.amountAlreadyReimbursed());

            log.info("Workflow step completed: remaining benefit");

            BigDecimal reimbursement =
                    calculationService.calculateReimbursement(
                            input.eligibleExpense(),
                            terms.reimbursementPercentage(),
                            remainingBenefit);

            log.info("Workflow step completed: reimbursement");

            BigDecimal outOfPocket =
                    calculationService.calculateOutOfPocketExpense(
                            input.eligibleExpense(),
                            reimbursement);

            log.info("Workflow step completed: out-of-pocket");

            String answer = """
                    Synthetic policy: %s

                    Annual benefit limit: CAD %s
                    Reimbursement rate: %s%%
                    Previously reimbursed: CAD %s
                    Remaining benefit before claim: CAD %s
                    Eligible expense: CAD %s
                    Estimated reimbursement: CAD %s
                    Unreimbursed eligible expense: CAD %s

                    This is a hypothetical calculation based on
                    supplied amounts and synthetic policy data.
                    It does not confirm coverage or approve a claim.
                    """.formatted(
                    terms.policyId(),
                    terms.annualLimit().toPlainString(),
                    terms.reimbursementPercentage().toPlainString(),
                    input.amountAlreadyReimbursed().toPlainString(),
                    remainingBenefit.toPlainString(),
                    input.eligibleExpense().toPlainString(),
                    reimbursement.toPlainString(),
                    outOfPocket.toPlainString()
            );

            log.info("Combined policy calculation workflow completed");

            return response(
                    WorkflowStatus.PROCESSED,
                    answer,
                    List.of(terms.policyId())
            );

        } catch (IllegalArgumentException ex) {

            return response(
                    WorkflowStatus.INVALID_INPUT,
                    "Calculation rejected: " + ex.getMessage(),
                    List.of()
            );
        }
    }

    private AgentResponse response(
            WorkflowStatus status,
            String answer,
            List<String> sourcePolicyIds) {

        return new AgentResponse(
                Intent.POLICY_AND_CALCULATION,
                "COMBINED_WORKFLOW",
                status,
                answer,
                sourcePolicyIds
        );
    }
}