package com.healthassist.ai.dto;

import java.util.List;
import com.healthassist.ai.dto.IntentClassification.Intent;

public record AgentResponse(

        Intent intent,
        String executionPath,
        WorkflowStatus status,
        String answer,
        List<String> sourcePolicyIds

) {

    public enum WorkflowStatus {

        PROCESSED,

        INSUFFICIENT_INFORMATION,

        REQUIRES_COMBINED_WORKFLOW,

        INVALID_INPUT,

        UNSUPPORTED
    }
}