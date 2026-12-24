package com.healthassist.ai.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PolicyKeywordExtractorTest {

    @Test
    void shouldExtractPhysiotherapyKeyword() {

        assertEquals(
                "physiotherapy",
                PolicyKeywordExtractor.extract(
                        "What is my PHYSIOTHERAPY limit?"
                ).orElseThrow()
        );
    }

    @Test
    void shouldRecognizePhysicalRehabilitation() {

        assertEquals(
                "physiotherapy",
                PolicyKeywordExtractor.extract(
                        "Is physical rehabilitation covered?"
                ).orElseThrow()
        );
    }

    @Test
    void shouldExtractPrescriptionKeyword() {

        assertEquals(
                "prescription drugs",
                PolicyKeywordExtractor.extract(
                        "Are prescription medications covered?"
                ).orElseThrow()
        );
    }

    @Test
    void shouldRecognizeDentalSynonyms() {

        assertEquals(
                "dental examinations",
                PolicyKeywordExtractor.extract(
                        "Are routine oral checkups included?"
                ).orElseThrow()
        );
    }

    @Test
    void shouldExtractMultipleUniqueKeywords() {

        assertEquals(
                "physiotherapy OR dental examinations",
                PolicyKeywordExtractor.extract(
                        "Physiotherapy, dental and physiotherapy"
                ).orElseThrow()
        );
    }

    @Test
    void shouldReturnEmptyForUnsupportedOrEmptyInput() {

        assertTrue(PolicyKeywordExtractor.extract(
                "How do I reset my computer password?"
        ).isEmpty());

        assertTrue(PolicyKeywordExtractor.extract(
                "Is chiropractic treatment covered?"
        ).isEmpty());

        assertTrue(PolicyKeywordExtractor.extract(
                ""
        ).isEmpty());

        assertTrue(PolicyKeywordExtractor.extract(
                null
        ).isEmpty());
    }
}