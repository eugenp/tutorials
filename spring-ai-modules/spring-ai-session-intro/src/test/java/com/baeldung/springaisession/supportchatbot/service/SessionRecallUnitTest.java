package com.baeldung.springaisession.supportchatbot.service;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.compaction.SlidingWindowCompactionStrategy;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.tool.SessionEventTools;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves the library's core recall-after-compaction guarantee without a real
 * model: an order number stated in the first turn is compacted out of the
 * active context window, yet still finds it in the archived history.
 */
class SessionRecallUnitTest {

    private static final String ORDER_NUMBER = "ORD-48213";

    @Test
    void whenEarlyTurnIsCompactedAway_thenConversationSearchStillFindsIt() {
        SessionService sessionService = DefaultSessionService.builder()
            .sessionRepository(InMemorySessionRepository.builder()
                .build())
            .build();

        String ticketId = "TICKET-1";
        sessionService.create(CreateSessionRequest.builder()
            .id(ticketId)
            .userId("customer")
            .build());

        appendTurn(sessionService, ticketId, "Hi, I'd like help with my order. The order number is " + ORDER_NUMBER + ".",
            "Sorry to hear that — let me look into it.");
        appendTurn(sessionService, ticketId, "It hasn't shipped yet, can you check the status?", "It's still in processing, should ship within 2 days.");
        appendTurn(sessionService, ticketId, "Ok, thanks for checking.", "You're welcome — anything else?");

        // Aggressively compact down to the last 2 events (i.e. the last turn only).
        sessionService.compact(ticketId, new TurnCountTrigger(2), SlidingWindowCompactionStrategy.builder()
            .maxEvents(2)
            .build());

        // The active window (what gets sent to the model) no longer contains the order
        // number.
        List<SessionEvent> activeEvents = sessionService.getEvents(ticketId, EventFilter.active());
        assertThat(activeEvents).noneMatch(e -> textOf(e).contains(ORDER_NUMBER));

        // But conversation_search — which searches the full archived history — still
        // finds it.
        SessionEventTools tools = SessionEventTools.builder(sessionService)
            .build();
        ToolContext toolContext = new ToolContext(Map.of(SessionEventTools.SESSION_ID_CONTEXT_KEY, ticketId));

        String result = tools.conversationSearch("checking recall storage", ORDER_NUMBER, 0, toolContext);

        assertThat(result).contains(ORDER_NUMBER);
    }

    private static void appendTurn(SessionService sessionService, String sessionId, String userText, String assistantText) {
        sessionService.appendMessage(sessionId, new UserMessage(userText));
        sessionService.appendMessage(sessionId, new AssistantMessage(assistantText));
    }

    private static String textOf(SessionEvent event) {
        String text = event.getMessage()
            .getText();
        return text != null ? text : "";
    }
}
