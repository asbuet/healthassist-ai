package com.healthassist.ai.service;

import com.healthassist.ai.tool.InsuranceTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class ToolEnabledAssistantService {

    private final ChatClient chatClient;
    private final InsuranceTools insuranceTools;
    private final String systemPrompt;

    public ToolEnabledAssistantService(
            ChatClient.Builder builder,
            InsuranceTools insuranceTools,
            @Value("classpath:prompts/insurance-assistant-system.txt")
            Resource promptResource) throws IOException {

        this.chatClient = builder.build();
        this.insuranceTools = insuranceTools;

        this.systemPrompt = promptResource
                .getContentAsString(StandardCharsets.UTF_8);
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .system(systemPrompt + """
        TOOL CALLING RULES:

        Select the appropriate tool based on the
        user's requested calculation.

        Use calculateRemainingBenefit to determine
        unused annual benefits.

        Use calculateReimbursement to estimate
        reimbursement for eligible expenses.

        Use calculateOutOfPocketExpense to determine
        the member's remaining expense.

        Use tools for all supported calculations.
        Do not perform these calculations independently.

        You may call multiple tools when required.
        Use successful results from earlier tools
        as inputs to subsequent tools.

        Never invent missing input values.
        Ask for clarification when required.

        If a tool rejects a calculation,
        do not treat its response as a valid amount.

        Do not override tool results.
        Do not approve insurance claims.

        Explain that calculations are based on
        supplied amounts and do not confirm
        actual insurance coverage.
        """)
                .user(question)
                .tools(insuranceTools)
                .call()
                .content();
    }
}