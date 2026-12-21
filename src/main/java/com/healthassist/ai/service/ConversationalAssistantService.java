package com.healthassist.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class ConversationalAssistantService {

    private final ChatClient chatClient;
    private final String systemPrompt;

    public ConversationalAssistantService(
            ChatClient.Builder builder,
            SessionService sessionService,
            @Value("classpath:prompts/insurance-assistant-system.txt")
            Resource promptResource) throws IOException {

        this.systemPrompt = promptResource
                .getContentAsString(StandardCharsets.UTF_8);

        this.chatClient = builder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .compaction(
                                        new TurnCountTrigger(20),
                                        WindowCompactionStrategy.builder()
                                                .lastTurns(10)
                                                .build()
                                )
                                .build()
                )
                .build();
    }

    public String askQuestion(
            String conversationId,
            String question) {

        return chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .advisors(
                        SessionAdvisors.session(conversationId)
                )
                .call()
                .content();
    }
}