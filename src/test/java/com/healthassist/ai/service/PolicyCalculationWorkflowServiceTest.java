package com.healthassist.ai.service;

import com.healthassist.ai.dto.AgentResponse;
import com.healthassist.ai.dto.AgentResponse.WorkflowStatus;
import com.healthassist.ai.dto.PolicyCalculationInput;
import com.healthassist.ai.dto.PolicyTerms;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PolicyCalculationWorkflowServiceTest {

    private PolicyTermsService policyTermsService;

    private PolicyCalculationWorkflowService workflowService;

    @BeforeEach
    void setUp() {

        policyTermsService = mock(PolicyTermsService.class);

        BenefitCalculationService calculationService =
                new BenefitCalculationService();

        workflowService =
                new PolicyCalculationWorkflowService(
                        policyTermsService,
                        calculationService
                );
    }

    @Test
    void shouldExecuteCombinedWorkflow() {

        configureValidPolicy();

        AgentResponse response = workflowService.execute(
                createInput("200", "0"));

        assertEquals(
                WorkflowStatus.PROCESSED, response.status());

        assertEquals(
                List.of("HA-001"), response.sourcePolicyIds());

        assertTrue(response.answer()
                .contains("Estimated reimbursement: CAD 160.00"));

        assertTrue(response.answer()
                .contains("Unreimbursed eligible expense: CAD 40.00"));
    }

    @Test
    void shouldEnforceRemainingAnnualBenefit() {

        configureValidPolicy();

        AgentResponse response = workflowService.execute(
                createInput("200", "500"));

        assertEquals(
                WorkflowStatus.PROCESSED, response.status());

        assertTrue(response.answer()
                .contains("Remaining benefit before claim: CAD 100.00"));

        assertTrue(response.answer()
                .contains("Estimated reimbursement: CAD 100.00"));

        assertTrue(response.answer()
                .contains("Unreimbursed eligible expense: CAD 100.00"));
    }

    @Test
    void shouldHandleUnavailablePolicyTerms() {

        when(policyTermsService.retrievePolicyTerms("HA-001"))
                .thenReturn(Optional.empty());

        AgentResponse response = workflowService.execute(
                createInput("200", "0"));

        assertEquals(
                WorkflowStatus.INSUFFICIENT_INFORMATION,
                response.status());

        assertTrue(response.sourcePolicyIds().isEmpty());
    }

    @Test
    void shouldRejectMissingInputsBeforeRetrieval() {

        PolicyCalculationInput input =
                new PolicyCalculationInput(
                        "HA-001",
                        new BigDecimal("200"),
                        null
                );

        AgentResponse response =
                workflowService.execute(input);

        assertEquals(
                WorkflowStatus.INSUFFICIENT_INFORMATION,
                response.status());

        verifyNoInteractions(policyTermsService);
    }

    @Test
    void shouldRejectNegativeExpense() {

        configureValidPolicy();

        AgentResponse response = workflowService.execute(
                createInput("-200", "0"));

        assertEquals(
                WorkflowStatus.INVALID_INPUT,
                response.status());

        assertTrue(response.answer()
                .contains("Calculation rejected"));
    }

    private void configureValidPolicy() {

        when(policyTermsService.retrievePolicyTerms("HA-001"))
                .thenReturn(Optional.of(
                        new PolicyTerms(
                                "HA-001",
                                new BigDecimal("600"),
                                new BigDecimal("80")
                        )
                ));
    }

    private PolicyCalculationInput createInput(
            String expense,
            String previouslyReimbursed) {

        return new PolicyCalculationInput(
                "HA-001",
                new BigDecimal(expense),
                new BigDecimal(previouslyReimbursed)
        );
    }
}