package com.healthassist.ai.controller;

import com.healthassist.ai.service.ConversationalAssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationalAssistantController {

    private final ConversationalAssistantService assistantService;

    public ConversationalAssistantController(
            ConversationalAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/{conversationId}/ask")
    public ConversationResponse ask(
            @PathVariable("conversationId") String conversationId,
            @RequestBody ConversationRequest request) {

        if (conversationId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Conversation ID cannot be empty");
        }

        if (request.question() == null
                || request.question().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty");
        }

        String answer = assistantService.askQuestion(
                conversationId,
                request.question());

        return new ConversationResponse(
                conversationId,
                answer);
    }

    public record ConversationRequest(String question) {}

    public record ConversationResponse(
            String conversationId,
            String answer) {}
}