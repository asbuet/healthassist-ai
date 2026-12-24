
package com.healthassist.ai.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class PolicyVectorService {

    private final VectorStore vectorStore;
    private final int topK;
    private final double similarityThreshold;
    private static final Pattern POLICY_ID_PATTERN =
            Pattern.compile(
                    "\\bHA-[0-9]{3}\\b",
                    Pattern.CASE_INSENSITIVE
            );

    public PolicyVectorService(
            VectorStore vectorStore,
            @Value("${healthassist.rag.top-k:2}")
            int topK,
            @Value("${healthassist.rag.similarity-threshold:0.52}")
            double similarityThreshold) {

        if (topK < 1 || topK > 10) {
            throw new IllegalArgumentException(
                    "RAG top-k must be between 1 and 10");
        }

        if (!Double.isFinite(similarityThreshold)
                || similarityThreshold < 0.0
                || similarityThreshold > 1.0) {

            throw new IllegalArgumentException(
                    "Invalid RAG similarity threshold");
        }

        this.vectorStore = vectorStore;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
    }

    private static List<String> extractPolicyIds(String question) {

        return POLICY_ID_PATTERN
                .matcher(question)
                .results()
                .map(match -> match.group()
                        .toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    static List<String> resolvePolicyIds(
            String question,
            String policyId) {

        if (policyId != null) {
            return List.of(policyId);
        }

        return extractPolicyIds(question);
    }
    public void loadSamplePolicies() {

        List<Document> documents = List.of(

                createDocument(
                        "HA-001",
                        "Physiotherapy",
                        "Physiotherapy is reimbursed at 80 percent "
                                + "of eligible expenses, up to a maximum "
                                + "of $600 per calendar year."
                ),

                createDocument(
                        "HA-002",
                        "Prescription Drugs",
                        "Eligible prescription drugs are reimbursed "
                                + "at 80 percent of approved costs."
                ),

                createDocument(
                        "HA-003",
                        "Dental",
                        "Dental examinations are covered twice "
                                + "per calendar year under this plan."
                )
        );

        vectorStore.add(documents);
    }

    public List<Document> searchPolicies(String question) {

        return searchPolicies(question, null);
    }

    public List<Document> searchPolicies(
            String question,
            String policyId) {

        var builder = SearchRequest.builder()
                .query(question)
                .topK(topK)
                .similarityThreshold(similarityThreshold);

        var filter = new FilterExpressionBuilder();

        List<String> policyIds =
                resolvePolicyIds(question, policyId);

        if (policyIds.size() == 1) {

            builder.filterExpression(
                    filter.eq(
                            "policyId",
                            policyIds.getFirst()
                    ).build()
            );

        } else if (policyIds.size() > 1) {

            builder.filterExpression(
                    filter.in(
                            "policyId",
                            policyIds.toArray()
                    ).build()
            );
        }

        return vectorStore.similaritySearch(builder.build());
    }

    private Document createDocument(
            String policyId,
            String category,
            String content) {

        String id = UUID.nameUUIDFromBytes(
                policyId.getBytes(StandardCharsets.UTF_8)
        ).toString();

        return Document.builder()
                .id(id)
                .text(content)
                .metadata("policyId", policyId)
                .metadata("category", category)
                .build();
    }
}
