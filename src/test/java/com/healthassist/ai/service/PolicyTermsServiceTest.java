package com.healthassist.ai.service;

import com.healthassist.ai.dto.PolicyTerms;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PolicyTermsServiceTest {

    private PolicyVectorService vectorService;
    private PolicyTermsService policyTermsService;

    @BeforeEach
    void setUp() {

        vectorService = mock(PolicyVectorService.class);

        policyTermsService =
                new PolicyTermsService(vectorService);
    }

    @Test
    void shouldExtractValidPolicyTerms() {

        Document document = createDocument(
                "HA-001",
                "Physiotherapy is reimbursed at 80 percent "
                        + "of eligible expenses, up to a maximum "
                        + "of $600 per calendar year."
        );

        when(vectorService.searchPolicies(
                anyString(),
                eq("HA-001")))
                .thenReturn(List.of(document));

        Optional<PolicyTerms> result =
                policyTermsService.retrievePolicyTerms("HA-001");

        assertTrue(result.isPresent());

        PolicyTerms terms = result.get();

        assertEquals("HA-001", terms.policyId());
        assertEquals(new BigDecimal("600"), terms.annualLimit());
        assertEquals(new BigDecimal("80"),
                terms.reimbursementPercentage());
    }

    @Test
    void shouldRejectIncorrectPolicyId() {

        Document document = createDocument(
                "HA-999",
                "Physiotherapy is reimbursed at 80 percent "
                        + "of eligible expenses, up to a maximum "
                        + "of $600 per calendar year."
        );

        when(vectorService.searchPolicies(
                anyString(),
                eq("HA-001")))
                .thenReturn(List.of(document));

        assertTrue(policyTermsService
                .retrievePolicyTerms("HA-001").isEmpty());
    }

    @Test
    void shouldRejectUnrecognizedPolicyContent() {

        Document document = createDocument(
                "HA-001",
                "Physiotherapy coverage details are unavailable."
        );

        when(vectorService.searchPolicies(
                anyString(),
                eq("HA-001")))
                .thenReturn(List.of(document));

        assertTrue(policyTermsService
                .retrievePolicyTerms("HA-001").isEmpty());
    }

    @Test
    void shouldRejectInvalidReimbursementPercentage() {

        Document document = createDocument(
                "HA-001",
                "Physiotherapy is reimbursed at 120 percent "
                        + "of eligible expenses, up to a maximum "
                        + "of $600 per calendar year."
        );

        when(vectorService.searchPolicies(
                anyString(),
                eq("HA-001")))
                .thenReturn(List.of(document));

        assertTrue(policyTermsService
                .retrievePolicyTerms("HA-001").isEmpty());
    }

    @Test
    void shouldRejectUnsupportedPolicyWithoutRetrieval() {

        assertTrue(policyTermsService
                .retrievePolicyTerms("HA-999").isEmpty());

        verifyNoInteractions(vectorService);
    }

    private Document createDocument(
            String policyId,
            String content) {

        return Document.builder()
                .text(content)
                .metadata("policyId", policyId)
                .build();
    }
}