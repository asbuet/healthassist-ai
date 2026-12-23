package com.healthassist.ai.service;

import com.healthassist.ai.dto.AgentResponse;
import com.healthassist.ai.dto.AgentResponse.WorkflowStatus;
import com.healthassist.ai.dto.IntentClassification;
import com.healthassist.ai.dto.IntentClassification.Intent;
import com.healthassist.ai.dto.RagAssistantResponse;
import com.healthassist.ai.dto.PolicyCalculationInput;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AgentWorkflowServiceTest {

    private IntentClassificationService classificationService;
    private InsuranceAssistantService insuranceService;
    private RagAssistantService ragService;
    private ToolEnabledAssistantService toolService;
    private PolicyCalculationWorkflowService combinedService;

    private AgentWorkflowService workflowService;

    @BeforeEach
    void setUp() {

        classificationService =
                mock(IntentClassificationService.class);

        insuranceService =
                mock(InsuranceAssistantService.class);

        ragService =
                mock(RagAssistantService.class);

        toolService =
                mock(ToolEnabledAssistantService.class);

        combinedService =
                mock(PolicyCalculationWorkflowService.class);

        workflowService = new AgentWorkflowService(
                classificationService,
                insuranceService,
                ragService,
                toolService,
                combinedService
        );
    }

    @Test
    void shouldRouteGeneralInformation() {

        String question = "What is coordination of benefits?";

        when(classificationService.classify(question))
                .thenReturn(new IntentClassification(
                        Intent.GENERAL_INFORMATION));

        when(insuranceService.askQuestion(question))
                .thenReturn("General insurance information");

        AgentResponse response =
                workflowService.askQuestion(question);

        assertEquals("GENERAL_AI", response.executionPath());
        assertEquals(WorkflowStatus.PROCESSED, response.status());

        verify(insuranceService).askQuestion(question);

        verifyNoInteractions(
                ragService, toolService, combinedService);
    }

    @Test
    void shouldRoutePolicyLookup() {

        String question = "What does HA-001 cover?";

        when(classificationService.classify(question))
                .thenReturn(new IntentClassification(
                        Intent.POLICY_LOOKUP));

        when(ragService.askQuestion(question))
                .thenReturn(new RagAssistantResponse(
                        "Annual benefit is $600",
                        RagAssistantResponse.RagStatus
                                .ANSWERED_FROM_SAMPLE_POLICIES,
                        List.of("HA-001")
                ));

        AgentResponse response =
                workflowService.askQuestion(question);

        assertEquals("RAG", response.executionPath());
        assertEquals(List.of("HA-001"),
                response.sourcePolicyIds());

        verify(ragService).askQuestion(question);

        verifyNoInteractions(
                insuranceService, toolService, combinedService);
    }

    @Test
    void shouldRouteBenefitCalculation() {

        String question = "Calculate my remaining benefit";

        when(classificationService.classify(question))
                .thenReturn(new IntentClassification(
                        Intent.BENEFIT_CALCULATION));

        when(toolService.askQuestion(question))
                .thenReturn("Remaining benefit: CAD 250.00");

        AgentResponse response =
                workflowService.askQuestion(question);

        assertEquals("BUSINESS_TOOLS",
                response.executionPath());

        assertEquals("Remaining benefit: CAD 250.00",
                response.answer());

        verify(toolService).askQuestion(question);

        verifyNoInteractions(
                insuranceService, ragService, combinedService);
    }

    @Test
    void shouldRouteCombinedWorkflow() {

        String question =
                "Calculate reimbursement using HA-001";

        PolicyCalculationInput input =
                new PolicyCalculationInput(
                        "HA-001",
                        new BigDecimal("200"),
                        new BigDecimal("500")
                );

        when(classificationService.classify(question))
                .thenReturn(new IntentClassification(
                        Intent.POLICY_AND_CALCULATION));

        when(combinedService.execute(input))
                .thenReturn(new AgentResponse(
                        Intent.POLICY_AND_CALCULATION,
                        "COMBINED_WORKFLOW",
                        WorkflowStatus.PROCESSED,
                        "Estimated reimbursement: CAD 100.00",
                        List.of("HA-001")
                ));

        AgentResponse response =
                workflowService.askQuestion(question, input);

        assertEquals("COMBINED_WORKFLOW",
                response.executionPath());

        assertEquals(WorkflowStatus.PROCESSED,
                response.status());

        verify(combinedService).execute(input);

        verifyNoInteractions(
                insuranceService, ragService, toolService);
    }

    @Test
    void shouldBlockUnsupportedRequests() {

        String question = "Approve my claim";

        when(classificationService.classify(question))
                .thenReturn(new IntentClassification(
                        Intent.UNSUPPORTED));

        AgentResponse response =
                workflowService.askQuestion(question);

        assertEquals("BLOCKED", response.executionPath());
        assertEquals(WorkflowStatus.UNSUPPORTED,
                response.status());

        verifyNoInteractions(
                insuranceService,
                ragService,
                toolService,
                combinedService
        );
    }

    @Test
    void shouldHandleMissingPolicyInformation() {

        String question = "What is my massage coverage?";

        when(classificationService.classify(question))
                .thenReturn(new IntentClassification(
                        Intent.POLICY_LOOKUP));

        when(ragService.askQuestion(question))
                .thenReturn(new RagAssistantResponse(
                        "Information not available",
                        RagAssistantResponse.RagStatus
                                .INSUFFICIENT_INFORMATION,
                        List.of()
                ));

        AgentResponse response =
                workflowService.askQuestion(question);

        assertEquals(
                WorkflowStatus.INSUFFICIENT_INFORMATION,
                response.status());

        assertTrue(response.sourcePolicyIds().isEmpty());

        verify(ragService).askQuestion(question);
    }

    @Test
    void shouldNotExecuteBusinessServicesWhenClassificationFails() {

        String question = "Calculate my benefit";

        when(classificationService.classify(question))
                .thenThrow(new IllegalStateException(
                        "Classification failed"));

        assertThrows(
                IllegalStateException.class,
                () -> workflowService.askQuestion(question)
        );

        verifyNoInteractions(
                insuranceService,
                ragService,
                toolService,
                combinedService
        );
    }
}