package com.healthassist.ai.service;

import com.healthassist.ai.dto.PolicyTerms;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PolicyTermsService {

    private final PolicyVectorService policyVectorService;

    private static final Pattern POLICY_PATTERN =
            Pattern.compile(
                    "^Physiotherapy is reimbursed at "
                            + "(\\d+(?:\\.\\d{1,2})?) percent "
                            + "of eligible expenses, up to a maximum of "
                            + "\\$(\\d+(?:\\.\\d{1,2})?) "
                            + "per calendar year\\.$",
                    Pattern.CASE_INSENSITIVE
            );

    public PolicyTermsService(
            PolicyVectorService policyVectorService) {

        this.policyVectorService = policyVectorService;
    }

    public Optional<PolicyTerms> retrievePolicyTerms(
            String policyId) {

        if (!"HA-001".equals(policyId)) {
            return Optional.empty();
        }

        List<Document> documents =
                policyVectorService.searchPolicies(
                        "HA-001 physiotherapy reimbursement "
                                + "annual coverage limit",
                        policyId);

        for (Document document : documents) {

            if (!policyId.equals(
                    document.getMetadata().get("policyId"))) {
                continue;
            }

            Matcher matcher =
                    POLICY_PATTERN.matcher(
                            document.getText().trim());

            if (!matcher.matches()) {
                continue;
            }

            BigDecimal percentage =
                    new BigDecimal(matcher.group(1));

            BigDecimal annualLimit =
                    new BigDecimal(matcher.group(2));

            if (percentage.compareTo(
                    new BigDecimal("100")) > 0) {
                continue;
            }

            return Optional.of(
                    new PolicyTerms(
                            policyId,
                            annualLimit,
                            percentage
                    )
            );
        }

        return Optional.empty();
    }
}