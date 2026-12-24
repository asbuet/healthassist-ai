package com.healthassist.ai.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PolicyVectorServiceTest {

    private VectorStore vectorStore;

    private PolicyVectorService service;

    @BeforeEach
    void setUp() {

        vectorStore = mock(VectorStore.class);

        service = new PolicyVectorService(
                vectorStore, 2, 0.52);
    }

    private SearchRequest captureRequest() {

        ArgumentCaptor<SearchRequest> captor =
                ArgumentCaptor.forClass(SearchRequest.class);

        verify(vectorStore)
                .similaritySearch(captor.capture());

        return captor.getValue();
    }

    @Test
    void shouldSearchWithoutMetadataFilter() {

        String question =
                "What is the annual physiotherapy limit?";

        when(vectorStore.similaritySearch(
                any(SearchRequest.class)))
                .thenReturn(List.of());

        service.searchPolicies(question);

        SearchRequest request = captureRequest();

        assertEquals(question, request.getQuery());
        assertEquals(2, request.getTopK());
        assertEquals(0.52,
                request.getSimilarityThreshold(), 0.0001);

        assertNull(request.getFilterExpression());
    }

    @Test
    void shouldApplyExactPolicyMetadataFilter() {

        when(vectorStore.similaritySearch(
                any(SearchRequest.class)))
                .thenReturn(List.of());

        service.searchPolicies(
                "Physiotherapy coverage", "HA-001");

        SearchRequest request = captureRequest();

        var expectedFilter =
                new FilterExpressionBuilder()
                        .eq("policyId", "HA-001")
                        .build();

        assertEquals(expectedFilter,
                request.getFilterExpression());
    }

    @Test
    void shouldReturnEmptyWhenNoPolicyMatches() {

        when(vectorStore.similaritySearch(
                any(SearchRequest.class)))
                .thenReturn(List.of());

        List<Document> result =
                service.searchPolicies(
                        "Physiotherapy coverage", "HA-999");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRespectCustomRetrievalConfiguration() {

        PolicyVectorService customService =
                new PolicyVectorService(
                        vectorStore, 5, 0.70);

        when(vectorStore.similaritySearch(
                any(SearchRequest.class)))
                .thenReturn(List.of());

        customService.searchPolicies("Dental coverage");

        SearchRequest request = captureRequest();

        assertEquals(5, request.getTopK());

        assertEquals(0.70,
                request.getSimilarityThreshold(), 0.0001);
    }

    @Test
    void shouldRejectInvalidTopK() {

        assertThrows(IllegalArgumentException.class,
                () -> new PolicyVectorService(
                        vectorStore, 0, 0.52));

        assertThrows(IllegalArgumentException.class,
                () -> new PolicyVectorService(
                        vectorStore, 11, 0.52));

        verifyNoInteractions(vectorStore);
    }

    @Test
    void shouldRejectInvalidSimilarityThreshold() {

        assertThrows(IllegalArgumentException.class,
                () -> new PolicyVectorService(
                        vectorStore, 2, -0.1));

        assertThrows(IllegalArgumentException.class,
                () -> new PolicyVectorService(
                        vectorStore, 2, 1.1));

        assertThrows(IllegalArgumentException.class,
                () -> new PolicyVectorService(
                        vectorStore, 2, Double.NaN));

        verifyNoInteractions(vectorStore);
    }

    @Test
    void shouldDetectPolicyIdFromQuestion() {

        service.searchPolicies(
                "What is the limit under HA-001?");

        var expected = new FilterExpressionBuilder()
                .eq("policyId", "HA-001")
                .build();

        assertEquals(expected,
                captureRequest().getFilterExpression());
    }

    @Test
    void shouldNormalizeLowercasePolicyId() {

        service.searchPolicies(
                "What is covered under ha-002?");

        var expected = new FilterExpressionBuilder()
                .eq("policyId", "HA-002")
                .build();

        assertEquals(expected,
                captureRequest().getFilterExpression());
    }

    @Test
    void shouldDetectMultiplePolicyIds() {

        service.searchPolicies(
                "Compare HA-001 and HA-003");

        var expected = new FilterExpressionBuilder()
                .in("policyId", "HA-001", "HA-003")
                .build();

        assertEquals(expected,
                captureRequest().getFilterExpression());
    }

    @Test
    void shouldRemoveDuplicatePolicyIds() {

        service.searchPolicies(
                "Is HA-001 the same as ha-001?");

        var expected = new FilterExpressionBuilder()
                .eq("policyId", "HA-001")
                .build();

        assertEquals(expected,
                captureRequest().getFilterExpression());
    }

    @Test
    void shouldApplyFilterForUnknownPolicyId() {

        service.searchPolicies(
                "What is covered under HA-999?");

        var expected = new FilterExpressionBuilder()
                .eq("policyId", "HA-999")
                .build();

        assertEquals(expected,
                captureRequest().getFilterExpression());
    }

    @Test
    void shouldPrioritizeExplicitPolicyId() {

        service.searchPolicies(
                "What is covered under HA-003?",
                "HA-001");

        var expected = new FilterExpressionBuilder()
                .eq("policyId", "HA-001")
                .build();

        assertEquals(expected,
                captureRequest().getFilterExpression());
    }
}