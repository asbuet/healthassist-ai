
package com.healthassist.ai.controller;

import com.healthassist.ai.service.InsuranceAssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/assistant")
public class InsuranceAssistantController {

    private final InsuranceAssistantService assistantService;

    public InsuranceAssistantController(
            InsuranceAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/ask")
    public AssistantResponse ask(
            @RequestBody AssistantRequest request) {

        if (request.question() == null
                || request.question().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty");
        }

        String answer = assistantService.askQuestion(
                request.question());

        return new AssistantResponse(answer);
    }

    public record AssistantRequest(String question) {}

    public record AssistantResponse(String answer) {}
}
