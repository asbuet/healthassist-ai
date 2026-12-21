
package com.healthassist.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class InsuranceAssistantService {

    private final ChatClient chatClient;
    private final String systemPrompt;

    public InsuranceAssistantService(
            ChatClient.Builder builder,
            @Value("classpath:prompts/insurance-assistant-system.txt")
            Resource promptResource) throws IOException {

        this.chatClient = builder.build();

        this.systemPrompt = promptResource.getContentAsString(
                StandardCharsets.UTF_8);

        if (systemPrompt.isBlank()) {
            throw new IllegalStateException(
                    "System prompt cannot be empty");
        }
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .call()
                .content();
    }
}
