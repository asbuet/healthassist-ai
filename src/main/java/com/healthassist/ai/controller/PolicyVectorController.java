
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
        if (request.policyId() != null
                && !request.policyId().matches("HA-[0-9]{3}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid policy ID format");
        }

        return policyVectorService
                .searchPolicies(
                        request.question(),
                        request.policyId()
                )
                .stream()
                .map(document -> new PolicySearchResponse(
                        document.getId(),
                        document.getText(),
                        document.getMetadata(),
                        document.getScore()
                ))
                .toList();
    }

    public record PolicySearchRequest(
            String question,
            String policyId
    ) {}

    public record PolicySearchResponse(
            String id,
            String content,
            Map<String, Object> metadata,
            Double similarityScore
    ) {}
}
