package com.healthassist.ai.service;

import com.healthassist.ai.dto.IntentClassification;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class IntentClassificationService {

    private final ChatClient chatClient;
    private final String classificationPrompt;

    public IntentClassificationService(
            ChatClient.Builder builder,
            @Value("classpath:prompts/intent-classification-system.txt")
            Resource promptResource) throws IOException {

        this.chatClient = builder.build();

        this.classificationPrompt = promptResource
                .getContentAsString(StandardCharsets.UTF_8);

        if (classificationPrompt.isBlank()) {
            throw new IllegalStateException(
                    "Intent classification prompt cannot be empty");
        }
    }

    public IntentClassification classify(String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty");
        }

        IntentClassification result = chatClient.prompt()
                .system(classificationPrompt)
                .user(question)
                .call()
                .entity(
                        IntentClassification.class,
                        spec -> spec.useProviderStructuredOutput()
                );

        if (result == null || result.intent() == null) {
            throw new IllegalStateException(
                    "Invalid intent classification response");
        }

        return result;
    }
}