package com.healthassist.ai.service;

import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class PolicyHybridService {

    private static final int RRF_K = 60;

    private final PolicyVectorService vectorService;

    private final PolicyKeywordService keywordService;

    private final int topK;

    public PolicyHybridService(
            PolicyVectorService vectorService,
            PolicyKeywordService keywordService,
            @Value("${healthassist.rag.top-k:2}")
            int topK) {

        this.vectorService = vectorService;
        this.keywordService = keywordService;
        this.topK = topK;
    }

    public List<HybridMatch> search(
            String question,
            String keywords,
            String policyId) {

        List<Document> semanticResults =
                vectorService.searchPolicies(
                        question, policyId);

        List<PolicyKeywordService.KeywordMatch> keywordResults =
                keywordService.search(
                        question, keywords, policyId);

        return fuse(
                semanticResults,
                keywordResults,
                topK
        );
    }

    static List<HybridMatch> fuse(
            List<Document> semanticResults,
            List<PolicyKeywordService.KeywordMatch> keywordResults,
            int topK) {

        Map<String, Candidate> candidates =
                new LinkedHashMap<>();

        // Process semantic search rankings.

        for (int i = 0; i < semanticResults.size(); i++) {

            Document document = semanticResults.get(i);

            Candidate candidate =
                    candidates.computeIfAbsent(
                            document.getId(),
                            id -> new Candidate(
                                    id,
                                    document.getText(),
                                    Objects.toString(
                                            document.getMetadata()
                                                    .get("policyId"),
                                            null),
                                    Objects.toString(
                                            document.getMetadata()
                                                    .get("category"),
                                            null)
                            )
                    );

            if (candidate.semanticRank == null) {

                candidate.semanticRank = i + 1;
                candidate.semanticScore =
                        document.getScore();
            }
        }

        // Process keyword search rankings.

        for (int i = 0; i < keywordResults.size(); i++) {

            var result = keywordResults.get(i);

            Candidate candidate =
                    candidates.computeIfAbsent(
                            result.id(),
                            id -> new Candidate(
                                    id,
                                    result.content(),
                                    result.policyId(),
                                    result.category()
                            )
                    );

            if (candidate.keywordRank == null) {

                candidate.keywordRank = i + 1;
                candidate.keywordScore =
                        result.keywordScore();
            }
        }

        // Calculate RRF scores and return ranked documents.

        return candidates.values().stream()
                .map(Candidate::toMatch)
                .sorted(
                        Comparator.comparingDouble(
                                        HybridMatch::rrfScore)
                                .reversed()
                                .thenComparing(
                                        HybridMatch::id)
                )
                .limit(topK)
                .toList();
    }

    private static double rankContribution(Integer rank) {

        return rank == null
                ? 0.0
                : 1.0 / (RRF_K + rank);
    }

    private static class Candidate {

        private final String id;
        private final String content;
        private final String policyId;
        private final String category;

        private Integer semanticRank;
        private Integer keywordRank;

        private Double semanticScore;
        private Double keywordScore;

        private Candidate(
                String id,
                String content,
                String policyId,
                String category) {

            this.id = id;
            this.content = content;
            this.policyId = policyId;
            this.category = category;
        }

        private HybridMatch toMatch() {

            double rrfScore =
                    rankContribution(semanticRank)
                            + rankContribution(keywordRank);

            return new HybridMatch(
                    id,
                    content,
                    policyId,
                    category,
                    semanticRank,
                    keywordRank,
                    semanticScore,
                    keywordScore,
                    rrfScore
            );
        }
    }

    public List<HybridMatch> searchAutomatically(
            String question,
            String policyId) {

        return retrieveAutomatically(
                question, policyId, false);
    }

    public List<HybridMatch> searchForGrounding(
            String question,
            String policyId) {

        return retrieveAutomatically(
                question, policyId, true);
    }

    private List<HybridMatch> retrieveAutomatically(
            String question,
            String policyId,
            boolean requireSemanticSupport) {

        var keywords =
                PolicyKeywordExtractor.extract(question);

        List<Document> semanticResults =
                vectorService.searchPolicies(
                        question, policyId);

        List<PolicyKeywordService.KeywordMatch> keywordResults =
                keywords.isPresent()
                        ? keywordService.search(
                        question,
                        keywords.get(),
                        policyId
                )
                        : List.of();

        return fuse(
                semanticResults,
                keywordResults,
                Integer.MAX_VALUE
        ).stream()
                .filter(result ->
                        !requireSemanticSupport
                                || result.semanticRank() != null)
                .limit(topK)
                .toList();
    }

    public record HybridMatch(
            String id,
            String content,
            String policyId,
            String category,
            Integer semanticRank,
            Integer keywordRank,
            Double semanticScore,
            Double keywordScore,
            double rrfScore
    ) {}
}