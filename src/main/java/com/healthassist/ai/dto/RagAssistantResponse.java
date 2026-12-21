
package com.healthassist.ai.dto;

import java.util.List;

public record RagAssistantResponse(
        String answer,
        RagStatus status,
        List<String> sourcePolicyIds
) {

    public enum RagStatus {
        ANSWERED_FROM_SAMPLE_POLICIES,
        INSUFFICIENT_INFORMATION
    }
}
