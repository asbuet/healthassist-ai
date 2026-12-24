package com.healthassist.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PolicyKeywordService {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private final int topK;

    public PolicyKeywordService(
            NamedParameterJdbcTemplate jdbcTemplate,
            @Value("${healthassist.rag.top-k:2}")
            int topK) {

        this.jdbcTemplate = jdbcTemplate;
        this.topK = topK;
    }

    public List<KeywordMatch> search(
            String question,
            String keywords,
            String policyId) {

        List<String> policyIds =
                PolicyVectorService.resolvePolicyIds(
                        question, policyId);

        String sql = """
                WITH search_query AS (
                    SELECT websearch_to_tsquery(
                        'english', :keywords
                    ) AS q
                )
                SELECT
                    CAST(id AS text) AS id,
                    content,
                    metadata->>'policyId' AS policy_id,
                    metadata->>'category' AS category,
                    ts_rank_cd(
                        to_tsvector('english', content), q
                    ) AS keyword_score
                FROM public.vector_store
                CROSS JOIN search_query
                WHERE to_tsvector('english', content) @@ q
                AND ts_rank_cd(
                    to_tsvector('english', content), q
                ) > 0
                """;

        MapSqlParameterSource parameters =
                new MapSqlParameterSource()
                        .addValue("keywords", keywords)
                        .addValue("topK", topK);

        if (!policyIds.isEmpty()) {

            sql += """
                    AND metadata->>'policyId' IN (:policyIds)
                    """;

            parameters.addValue("policyIds", policyIds);
        }

        sql += """
                ORDER BY keyword_score DESC, id
                LIMIT :topK
                """;

        return jdbcTemplate.query(
                sql,
                parameters,
                (rs, rowNum) -> new KeywordMatch(
                        rs.getString("id"),
                        rs.getString("content"),
                        rs.getString("policy_id"),
                        rs.getString("category"),
                        rs.getDouble("keyword_score")
                )
        );
    }

    public record KeywordMatch(
            String id,
            String content,
            String policyId,
            String category,
            double keywordScore
    ) {}
}