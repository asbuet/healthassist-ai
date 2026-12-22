package com.healthassist.ai.service;

import com.healthassist.ai.dto.AgentResponse;
import com.healthassist.ai.dto.AgentResponse.WorkflowStatus;
import com.healthassist.ai.dto.IntentClassification;
import com.healthassist.ai.dto.RagAssistantResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import com.healthassist.ai.dto.PolicyCalculationInput;

@Service
public class AgentWorkflowService {

    private static final Logger log =
            LoggerFactory.getLogger(AgentWorkflowService.class);
    private final PolicyCalculationWorkflowService policyCalculationWorkflowService;
    private final IntentClassificationService classificationService;
    private final InsuranceAssistantService insuranceService;
    private final RagAssistantService ragService;
    private final ToolEnabledAssistantService toolService;

    public AgentWorkflowService(
            IntentClassificationService classificationService,
            InsuranceAssistantService insuranceService,
            RagAssistantService ragService,
            ToolEnabledAssistantService toolService,
            PolicyCalculationWorkflowService
                    policyCalculationWorkflowService) {

        this.classificationService = classificationService;
        this.insuranceService = insuranceService;
        this.ragService = ragService;
        this.toolService = toolService;
        this.policyCalculationWorkflowService =
                policyCalculationWorkflowService;
    }

    public AgentResponse askQuestion(String question) {

        return askQuestion(question, null);
    }

    public AgentResponse askQuestion(
            String question,
            PolicyCalculationInput calculationInput) {
        {

            IntentClassification classification =
                    classificationService.classify(question);

            IntentClassification.Intent intent =
                    classification.intent();

            log.info("Agent classified intent: {}", intent);

            return switch (intent) {

                case GENERAL_INFORMATION -> new AgentResponse(
                        intent,
                        "GENERAL_AI",
                        WorkflowStatus.PROCESSED,
                        insuranceService.askQuestion(question),
                        List.of()
                );

                case POLICY_LOOKUP -> {

                    RagAssistantResponse ragResponse =
                            ragService.askQuestion(question);

                    WorkflowStatus status =
                            ragResponse.status() ==
                                    RagAssistantResponse.RagStatus
                                            .ANSWERED_FROM_SAMPLE_POLICIES
                                    ? WorkflowStatus.PROCESSED
                                    : WorkflowStatus.INSUFFICIENT_INFORMATION;

                    yield new AgentResponse(
                            intent,
                            "RAG",
                            status,
                            ragResponse.answer(),
                            ragResponse.sourcePolicyIds()
                    );
                }

                case BENEFIT_CALCULATION -> new AgentResponse(
                        intent,
                        "BUSINESS_TOOLS",
                        WorkflowStatus.PROCESSED,
                        toolService.askQuestion(question),
                        List.of()
                );

                case POLICY_AND_CALCULATION -> policyCalculationWorkflowService.execute(
                        calculationInput);

                case UNSUPPORTED -> new AgentResponse(
                        intent,
                        "BLOCKED",
                        WorkflowStatus.UNSUPPORTED,
                        "This request is outside HealthAssist AI's "
                                + "supported capabilities.",
                        List.of()
                );
            };
        }
    }
}