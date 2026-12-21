
package com.healthassist.ai.controller;

import com.healthassist.ai.service.InsuranceAssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.healthassist.ai.dto.StructuredAssistantResponse;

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


    @PostMapping("/ask-structured")
    public StructuredAssistantResponse askStructured(
            @RequestBody AssistantRequest request) {

        if (request.question() == null
                || request.question().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty");
        }

        StructuredAssistantResponse response =
                assistantService.askStructuredQuestion(
                        request.question());

        if (response == null
                || response.status() == null
                || response.answer() == null
                || response.answer().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid AI response");
        }

        return response;
    }


    public record AssistantRequest(String question) {}

    public record AssistantResponse(String answer) {}
}
