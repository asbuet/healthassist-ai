package com.healthassist.ai.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PolicyHybridServiceTest {

    private Document semantic(
            String id,
            String policyId) {

        return Document.builder()
                .id(id)
                .text("Sample policy content")
                .metadata("policyId", policyId)
                .metadata("category", "Sample")
                .score(0.75)
                .build();
    }

    private PolicyKeywordService.KeywordMatch keyword(
            String id,
            String policyId) {

        return new PolicyKeywordService.KeywordMatch(
                id,
                "Sample policy content",
                policyId,
                "Sample",
                0.10
        );
    }

    @Test
    void shouldFuseMatchingDocuments() {

        var results = PolicyHybridService.fuse(
                List.of(semantic("doc-a", "HA-001")),
                List.of(keyword("doc-a", "HA-001")),
                2
        );

        assertEquals(1, results.size());

        var result = results.getFirst();

        assertEquals("HA-001", result.policyId());

        assertEquals(Integer.valueOf(1),
                result.semanticRank());

        assertEquals(Integer.valueOf(1),
                result.keywordRank());

        assertEquals(2.0 / 61,
                result.rrfScore(), 0.000001);
    }

    @Test
    void shouldPrioritizeDocumentsFoundByBothSearches() {

        var results = PolicyHybridService.fuse(
                List.of(
                        semantic("doc-a", "HA-001"),
                        semantic("doc-b", "HA-002")
                ),
                List.of(
                        keyword("doc-b", "HA-002"),
                        keyword("doc-c", "HA-003")
                ),
                3
        );

        assertEquals(3, results.size());

        assertEquals("HA-002",
                results.getFirst().policyId());

        assertEquals(
                1.0 / 62 + 1.0 / 61,
                results.getFirst().rrfScore(),
                0.000001
        );
    }

    @Test
    void shouldSupportSemanticOnlyResults() {

        var results = PolicyHybridService.fuse(
                List.of(semantic("doc-a", "HA-001")),
                List.of(),
                2
        );

        assertEquals(1, results.size());
        assertNull(results.getFirst().keywordRank());
        assertNull(results.getFirst().keywordScore());

        assertEquals(
                1.0 / 61,
                results.getFirst().rrfScore(),
                0.000001
        );
    }

    @Test
    void shouldSupportKeywordOnlyResults() {

        var results = PolicyHybridService.fuse(
                List.of(),
                List.of(keyword("doc-c", "HA-003")),
                2
        );

        assertEquals(1, results.size());
        assertNull(results.getFirst().semanticRank());
        assertNull(results.getFirst().semanticScore());

        assertEquals(
                1.0 / 61,
                results.getFirst().rrfScore(),
                0.000001
        );
    }

    @Test
    void shouldReturnEmptyWhenBothSearchesAreEmpty() {

        var results = PolicyHybridService.fuse(
                List.of(),
                List.of(),
                2
        );

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldPreventDuplicateScoreContributions() {

        var results = PolicyHybridService.fuse(
                List.of(
                        semantic("doc-a", "HA-001"),
                        semantic("doc-a", "HA-001")
                ),
                List.of(
                        keyword("doc-a", "HA-001"),
                        keyword("doc-a", "HA-001")
                ),
                2
        );

        assertEquals(1, results.size());

        assertEquals(
                2.0 / 61,
                results.getFirst().rrfScore(),
                0.000001
        );
    }

    @Test
    void shouldEnforceTopKLimit() {

        var results = PolicyHybridService.fuse(
                List.of(
                        semantic("doc-a", "HA-001"),
                        semantic("doc-b", "HA-002")
                ),
                List.of(
                        keyword("doc-c", "HA-003")
                ),
                2
        );

        assertEquals(2, results.size());
    }

    @Test
    void shouldResolveTiesDeterministically() {

        var results = PolicyHybridService.fuse(
                List.of(semantic("doc-b", "HA-002")),
                List.of(keyword("doc-a", "HA-001")),
                2
        );

        assertEquals(
                results.get(0).rrfScore(),
                results.get(1).rrfScore(),
                0.000001
        );

        assertEquals("doc-a", results.get(0).id());
        assertEquals("doc-b", results.get(1).id());
    }

    @Test
    void shouldDelegateWithIdenticalPolicyConstraints() {

        var vectorService =
                mock(PolicyVectorService.class);

        var keywordService =
                mock(PolicyKeywordService.class);

        var hybridService =
                new PolicyHybridService(
                        vectorService,
                        keywordService,
                        2
                );

        String question = "Physiotherapy coverage";
        String keywords = "physiotherapy";
        String policyId = "HA-001";

        when(vectorService.searchPolicies(
                question, policyId))
                .thenReturn(List.of(
                        semantic("doc-a", policyId)));

        when(keywordService.search(
                question, keywords, policyId))
                .thenReturn(List.of(
                        keyword("doc-a", policyId)));

        var results = hybridService.search(
                question, keywords, policyId);

        assertEquals(1, results.size());

        assertEquals(policyId,
                results.getFirst().policyId());

        verify(vectorService).searchPolicies(
                question, policyId);

        verify(keywordService).search(
                question, keywords, policyId);
    }

    @Test
    void shouldAutomaticallyGenerateSearchKeywords() {

        var vectorService =
                mock(PolicyVectorService.class);

        var keywordService =
                mock(PolicyKeywordService.class);

        var service = new PolicyHybridService(
                vectorService, keywordService, 2);

        String question = "Are routine oral checkups included?";

        when(vectorService.searchPolicies(
                question, null))
                .thenReturn(List.of(
                        semantic("doc-c", "HA-003")));

        when(keywordService.search(
                question, "dental examinations", null))
                .thenReturn(List.of(
                        keyword("doc-c", "HA-003")));

        var results =
                service.searchAutomatically(question, null);

        assertEquals(1, results.size());

        assertEquals("HA-003",
                results.getFirst().policyId());

        verify(keywordService).search(
                question, "dental examinations", null);
    }

    @Test
    void shouldSkipKeywordSearchWhenNoKeywordsRecognized() {

        var vectorService =
                mock(PolicyVectorService.class);

        var keywordService =
                mock(PolicyKeywordService.class);

        var service = new PolicyHybridService(
                vectorService, keywordService, 2);

        String question =
                "How do I reset my computer password?";

        when(vectorService.searchPolicies(
                question, null))
                .thenReturn(List.of());

        var results =
                service.searchAutomatically(question, null);

        assertTrue(results.isEmpty());

        verify(vectorService)
                .searchPolicies(question, null);

        verifyNoInteractions(keywordService);
    }

    @Test
    void shouldExcludeKeywordOnlyDocumentsFromGrounding() {

        var vectorService =
                mock(PolicyVectorService.class);

        var keywordService =
                mock(PolicyKeywordService.class);

        var service = new PolicyHybridService(
                vectorService, keywordService, 2);

        String question = "What is dental coverage?";

        when(vectorService.searchPolicies(
                question, null))
                .thenReturn(List.of());

        when(keywordService.search(
                question, "dental examinations", null))
                .thenReturn(List.of(
                        keyword("doc-c", "HA-003")));

        var results =
                service.searchForGrounding(question, null);

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldPreserveSemanticDocumentsForGrounding() {

        var vectorService =
                mock(PolicyVectorService.class);

        var keywordService =
                mock(PolicyKeywordService.class);

        var service = new PolicyHybridService(
                vectorService, keywordService, 2);

        String question = "Compare physiotherapy and dental";

        when(vectorService.searchPolicies(
                question, null))
                .thenReturn(List.of(
                        semantic("doc-a", "HA-001")));

        when(keywordService.search(
                question,
                "physiotherapy OR dental examinations",
                null))
                .thenReturn(List.of(
                        keyword("doc-a", "HA-001"),
                        keyword("doc-c", "HA-003")));

        var results =
                service.searchForGrounding(question, null);

        assertEquals(1, results.size());

        assertEquals("HA-001",
                results.getFirst().policyId());
    }

    @Test
    void shouldApplyTopKAfterGroundingFilter() {

        var vectorService =
                mock(PolicyVectorService.class);

        var keywordService =
                mock(PolicyKeywordService.class);

        var service = new PolicyHybridService(
                vectorService, keywordService, 1);

        String question = "Compare physiotherapy and dental";

        when(vectorService.searchPolicies(
                question, null))
                .thenReturn(List.of(
                        semantic("doc-z", "HA-001")));

        when(keywordService.search(
                question,
                "physiotherapy OR dental examinations",
                null))
                .thenReturn(List.of(
                        keyword("doc-a", "HA-003")));

        var results =
                service.searchForGrounding(question, null);

        assertEquals(1, results.size());

        assertEquals("HA-001",
                results.getFirst().policyId());
    }
}