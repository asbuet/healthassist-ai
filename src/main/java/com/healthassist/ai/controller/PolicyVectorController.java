
package com.healthassist.ai.controller;

import com.healthassist.ai.service.PolicyVectorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyVectorController {

    private final PolicyVectorService policyVectorService;

    public PolicyVectorController(
            PolicyVectorService policyVectorService) {

        this.policyVectorService = policyVectorService;
    }

    @PostMapping("/load-samples")
    public Map<String, String> loadSamples() {

        policyVectorService.loadSamplePolicies();

        return Map.of(
                "message",
                "Sample policies loaded successfully"
        );
    }

    @PostMapping("/search")
    public List<PolicySearchResponse> search(
            @RequestBody PolicySearchRequest request) {

        if (request.question() == null
                || request.question().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty");
        }

        return policyVectorService
                .searchPolicies(request.question())
                .stream()
                .map(document -> new PolicySearchResponse(
                        document.getId(),
                        document.getText(),
                        document.getMetadata()
                ))
                .toList();
    }

    public record PolicySearchRequest(
            String question
    ) {}

    public record PolicySearchResponse(
            String id,
            String content,
            Map<String, Object> metadata
    ) {}
}
