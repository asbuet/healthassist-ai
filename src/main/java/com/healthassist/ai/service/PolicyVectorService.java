
package com.healthassist.ai.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class PolicyVectorService {

    private final VectorStore vectorStore;

    public PolicyVectorService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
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

        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(2)
                        .similarityThresholdAll()
                        .build()
        );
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
