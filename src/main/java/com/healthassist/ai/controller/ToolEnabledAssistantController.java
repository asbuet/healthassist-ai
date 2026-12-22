package com.healthassist.ai.controller;

import com.healthassist.ai.service.ToolEnabledAssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/tools")
public class ToolEnabledAssistantController {

    private final ToolEnabledAssistantService assistantService;

    public ToolEnabledAssistantController(
            ToolEnabledAssistantService assistantService) {

        this.assistantService = assistantService;
    }

    @PostMapping("/ask")
    public ToolResponse ask(@RequestBody ToolRequest request) {

        if (request.question() == null
                || request.question().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty");
        }

        String answer = assistantService.askQuestion(
                request.question());

        return new ToolResponse(answer);
    }

    public record ToolRequest(String question) {}

    public record ToolResponse(String answer) {}
}