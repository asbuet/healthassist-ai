package com.healthassist.ai.service;

import com.healthassist.ai.dto.AgentResponse;
import com.healthassist.ai.dto.PolicyCalculationInput;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import org.springframework.stereotype.Service;

@Service
public class AgentMetricsService {

    private final MeterRegistry meterRegistry;
    private final AgentWorkflowService workflowService;

    public AgentMetricsService(
            MeterRegistry meterRegistry,
            AgentWorkflowService workflowService) {

        this.meterRegistry = meterRegistry;
        this.workflowService = workflowService;
    }

    public AgentResponse execute(
            String question,
            PolicyCalculationInput calculationInput) {

        Timer.Sample sample = Timer.start(meterRegistry);

        String intent = "UNKNOWN";
        String status = "ERROR";

        try {

            AgentResponse response =
                    workflowService.askQuestion(
                            question,
                            calculationInput);

            intent = response.intent().name();
            status = response.status().name();

            return response;

        } finally {

            sample.stop(
                    Timer.builder("healthassist.agent.request")
                            .description(
                                    "HealthAssist agent workflow execution time")
                            .tag("intent", intent)
                            .tag("status", status)
                            .register(meterRegistry)
            );
        }
    }
}