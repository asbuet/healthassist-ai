package com.healthassist.ai.service;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

final class PolicyKeywordExtractor {

    private static final Pattern PHYSIOTHERAPY =
            Pattern.compile(
                    "\\b(?:physiotherapy|physiotherapists?"
                            + "|physical therapy"
                            + "|physical rehabilitation)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern PRESCRIPTION =
            Pattern.compile(
                    "\\b(?:prescriptions?"
                            + "|prescription drugs?"
                            + "|prescription medications?)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern DENTAL =
            Pattern.compile(
                    "\\b(?:dental|dentists?"
                            + "|oral checkups?"
                            + "|oral check-ups?)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private PolicyKeywordExtractor() {
    }

    static Optional<String> extract(String question) {

        if (question == null || question.isBlank()) {
            return Optional.empty();
        }

        Set<String> keywords = new LinkedHashSet<>();

        if (PHYSIOTHERAPY.matcher(question).find()) {
            keywords.add("physiotherapy");
        }

        if (PRESCRIPTION.matcher(question).find()) {
            keywords.add("prescription drugs");
        }

        if (DENTAL.matcher(question).find()) {
            keywords.add("dental examinations");
        }

        if (keywords.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                String.join(" OR ", keywords)
        );
    }
}