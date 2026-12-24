package com.healthassist.ai.controller;

import com.healthassist.ai.service.PolicyKeywordService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import com.healthassist.ai.service.PolicyHybridService;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyKeywordController {

    private final PolicyKeywordService keywordService;
    private final PolicyHybridService hybridService;

    public PolicyKeywordController(
            PolicyKeywordService keywordService,
            PolicyHybridService hybridService) {

        this.keywordService = keywordService;
        this.hybridService = hybridService;
    }

    private void validateRequest(
            KeywordSearchRequest request) {

        if (request.question() == null
                || request.question().isBlank()
                || request.question().length() > 1000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid question");
        }

        if (request.keywords() == null
                || request.keywords().isBlank()
                || request.keywords().length() > 250) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid search keywords");
        }

        if (request.policyId() != null
                && !request.policyId().matches(
                "HA-[0-9]{3}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid policy ID format");
        }
    }

    @PostMapping("/keyword-search")
    public List<PolicyKeywordService.KeywordMatch> search(
            @RequestBody KeywordSearchRequest request) {

        validateRequest(request);

        return keywordService.search(
                request.question(),
                request.keywords(),
                request.policyId()
        );
    }

    @PostMapping("/hybrid-search")
    public List<PolicyHybridService.HybridMatch> hybridSearch(
            @RequestBody KeywordSearchRequest request) {

        validateRequest(request);

        return hybridService.search(
                request.question(),
                request.keywords(),
                request.policyId()
        );
    }
    public record KeywordSearchRequest(
            String question,
            String keywords,
            String policyId
    ) {}

    @PostMapping("/hybrid-search/auto")
    public List<PolicyHybridService.HybridMatch>
    automaticHybridSearch(
            @RequestBody AutoHybridSearchRequest request) {

        if (request.question() == null
                || request.question().isBlank()
                || request.question().length() > 1000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid question");
        }

        if (request.policyId() != null
                && !request.policyId().matches(
                "HA-[0-9]{3}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid policy ID format");
        }

        return hybridService.searchAutomatically(
                request.question(),
                request.policyId()
        );
    }

    public record AutoHybridSearchRequest(
            String question,
            String policyId
    ) {}
}