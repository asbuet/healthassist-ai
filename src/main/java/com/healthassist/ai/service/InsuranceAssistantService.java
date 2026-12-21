
package com.healthassist.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class InsuranceAssistantService {

    private final ChatClient chatClient;

    public InsuranceAssistantService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .system("""
                        You are HealthAssist AI,
                        a helpful insurance information assistant.
                        Provide concise answers.
                        Do not invent policy information.
                        If you are unsure, say so.
                        """)
                .user(question)
                .call()
                .content();
    }
}
