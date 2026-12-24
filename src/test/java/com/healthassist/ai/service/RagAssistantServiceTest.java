package com.healthassist.ai.service;

import com.healthassist.ai.dto.RagAssistantResponse;
import com.healthassist.ai.dto.RagAssistantResponse.RagStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.ai.chat.client.ChatClient;

import static org.mockito.Mockito.*;

class RagAssistantServiceTest {

    @Test
    void shouldRemoveCitationsWhenInformationIsInsufficient() {

        var response = new RagAssistantResponse(
                "Information is unavailable.",
                RagStatus.INSUFFICIENT_INFORMATION,
                List.of("HA-001")
        );

        var result = RagAssistantService.validateResponse(
                response, List.of("HA-001"));

        assertEquals(
                RagStatus.INSUFFICIENT_INFORMATION,
                result.status());

        assertTrue(result.sourcePolicyIds().isEmpty());

        assertEquals(
                "No sufficient policy information was found "
                        + "in the supplied sample policies.",
                result.answer());
    }

    @Test
    void shouldHandleInsufficientInformationWithoutCitations() {

        var response = new RagAssistantResponse(
                "No information found.",
                RagStatus.INSUFFICIENT_INFORMATION,
                List.of()
        );

        var result = RagAssistantService.validateResponse(
                response, List.of("HA-001"));

        assertTrue(result.sourcePolicyIds().isEmpty());

        assertEquals(
                RagStatus.INSUFFICIENT_INFORMATION,
                result.status());
    }

    @Test
    void shouldPreserveValidGroundedResponse() {

        var response = new RagAssistantResponse(
                "Maximum reimbursement is CAD 600.",
                RagStatus.ANSWERED_FROM_SAMPLE_POLICIES,
                List.of("HA-001")
        );

        var result = RagAssistantService.validateResponse(
                response, List.of("HA-001"));

        assertEquals(response, result);
    }

    @Test
    void shouldRejectGroundedResponseWithoutCitations() {

        var response = new RagAssistantResponse(
                "Maximum reimbursement is CAD 600.",
                RagStatus.ANSWERED_FROM_SAMPLE_POLICIES,
                List.of()
        );

        assertThrows(
                IllegalStateException.class,
                () -> RagAssistantService.validateResponse(
                        response, List.of("HA-001")));
    }

    @Test
    void shouldRejectUnknownPolicyCitations() {

        var response = new RagAssistantResponse(
                "Maximum reimbursement is CAD 600.",
                RagStatus.ANSWERED_FROM_SAMPLE_POLICIES,
                List.of("HA-999")
        );

        assertThrows(
                IllegalStateException.class,
                () -> RagAssistantService.validateResponse(
                        response, List.of("HA-001")));
    }

    @Test
    void shouldReturnInsufficientInformationWithoutCallingAi() {

        ChatClient.Builder builder =
                mock(ChatClient.Builder.class);

        ChatClient chatClient =
                mock(ChatClient.class);

        PolicyHybridService hybridService =
                mock(PolicyHybridService.class);

        when(builder.build()).thenReturn(chatClient);

        String question =
                "What is the annual massage therapy limit?";

        when(hybridService.searchForGrounding(
                question, null))
                .thenReturn(List.of());

        var service = new RagAssistantService(
                builder, hybridService);

        var result = service.askQuestion(question);

        assertEquals(
                RagStatus.INSUFFICIENT_INFORMATION,
                result.status());

        assertTrue(result.sourcePolicyIds().isEmpty());

        verifyNoInteractions(chatClient);
    }
}