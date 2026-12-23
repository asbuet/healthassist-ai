package com.healthassist.ai.controller;

import com.healthassist.ai.dto.AgentResponse;
import com.healthassist.ai.service.AgentMetricsService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.healthassist.ai.dto.PolicyCalculationInput;

@RestController
@RequestMapping("/api/v1/agent")
public class AgentController {

    private final AgentMetricsService metricsService;

    public AgentController(
            AgentMetricsService metricsService) {

        this.metricsService = metricsService;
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
        if (request.question().length() > 2000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot exceed 2000 characters");
        }

        return metricsService.execute(
                request.question(),
                request.calculationInput());
    }

    public record AgentRequest(
            String question,
            PolicyCalculationInput calculationInput
    ) {}
}