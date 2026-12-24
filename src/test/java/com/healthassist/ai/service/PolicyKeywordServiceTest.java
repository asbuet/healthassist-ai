package com.healthassist.ai.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PolicyKeywordServiceTest {

    private NamedParameterJdbcTemplate jdbcTemplate;

    private PolicyKeywordService service;

    @BeforeEach
    void setUp() {

        jdbcTemplate =
                mock(NamedParameterJdbcTemplate.class);

        service = new PolicyKeywordService(
                jdbcTemplate, 2);
    }

    private record CapturedQuery(
            String sql,
            SqlParameterSource parameters
    ) {}

    private CapturedQuery captureQuery() {

        var sqlCaptor =
                ArgumentCaptor.forClass(String.class);

        var parameterCaptor =
                ArgumentCaptor.forClass(
                        SqlParameterSource.class);

        verify(jdbcTemplate).query(
                sqlCaptor.capture(),
                parameterCaptor.capture(),
                ArgumentMatchers
                        .<RowMapper<PolicyKeywordService.KeywordMatch>>any()
        );

        return new CapturedQuery(
                sqlCaptor.getValue(),
                parameterCaptor.getValue()
        );
    }

    @Test
    void shouldConstructUnfilteredKeywordQuery() {

        service.search(
                "What is physiotherapy coverage?",
                "physiotherapy",
                null
        );

        var query = captureQuery();

        assertTrue(query.sql().contains(
                "websearch_to_tsquery"));

        assertFalse(query.sql().contains(
                "IN (:policyIds)"));

        assertEquals("physiotherapy",
                query.parameters().getValue("keywords"));

        assertEquals(2,
                query.parameters().getValue("topK"));
    }

    @Test
    void shouldApplyAutomaticPolicyIdFilter() {

        service.search(
                "What does HA-001 cover?",
                "physiotherapy",
                null
        );

        var query = captureQuery();

        assertTrue(query.sql().contains(
                "IN (:policyIds)"));

        assertEquals(List.of("HA-001"),
                query.parameters().getValue("policyIds"));
    }

    @Test
    void shouldPrioritizeExplicitPolicyId() {

        service.search(
                "What does HA-003 cover?",
                "physiotherapy OR dental",
                "HA-001"
        );

        var query = captureQuery();

        assertEquals(List.of("HA-001"),
                query.parameters().getValue("policyIds"));
    }

    @Test
    void shouldSupportMultiplePolicyIds() {

        service.search(
                "Compare HA-001 and HA-003",
                "physiotherapy OR dental",
                null
        );

        var query = captureQuery();

        assertEquals(
                List.of("HA-001", "HA-003"),
                query.parameters().getValue("policyIds"));
    }

    @Test
    void shouldPreserveFilterForUnknownPolicy() {

        service.search(
                "What does HA-999 cover?",
                "physiotherapy",
                null
        );

        var query = captureQuery();

        assertEquals(List.of("HA-999"),
                query.parameters().getValue("policyIds"));
    }

    @Test
    void shouldBindUntrustedKeywordsAsParameters() {

        String keywords =
                "physiotherapy' OR '1'='1";

        service.search(
                "Test keyword validation",
                keywords,
                null
        );

        var query = captureQuery();

        assertFalse(query.sql().contains(keywords));

        assertEquals(keywords,
                query.parameters().getValue("keywords"));

        assertTrue(query.sql().contains(":keywords"));
    }
}