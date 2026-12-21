
package com.healthassist.ai.dto;

public record StructuredAssistantResponse(
        String answer,
        AnswerStatus status
) {

    public enum AnswerStatus {

        GENERAL_INFORMATION,

        MORE_INFORMATION_REQUIRED,

        OUT_OF_SCOPE,

        CANNOT_APPROVE_CLAIM
    }
}
