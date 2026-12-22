package com.healthassist.ai.dto;

public record IntentClassification(Intent intent) {

    public enum Intent {

        GENERAL_INFORMATION,

        POLICY_LOOKUP,

        BENEFIT_CALCULATION,

        POLICY_AND_CALCULATION,

        UNSUPPORTED
    }
}