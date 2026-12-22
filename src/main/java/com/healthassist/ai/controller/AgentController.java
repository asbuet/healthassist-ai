package com.healthassist.ai.controller;

import com.healthassist.ai.dto.AgentResponse;
import com.healthassist.ai.service.AgentWorkflowService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.healthassist.ai.dto.PolicyCalculationInput;

@RestController
@RequestMapping("/api/v1/agent")
public class AgentController {

    private final AgentWorkflowService workflowService;

    public AgentController(
            AgentWorkflowService workflowService) {

        this.workflowService = workflowService;
    }

    @PostMapping("/ask")
    public AgentResponse ask(
            @RequestBody AgentRequest request) {

        if (request.question() == null
                || request.question().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty");
        }

        return workflowService.askQuestion(
                request.question(),
                request.calculationInput());
    }

    public record AgentRequest(
            String question,
            PolicyCalculationInput calculationInput
    ) {}
}