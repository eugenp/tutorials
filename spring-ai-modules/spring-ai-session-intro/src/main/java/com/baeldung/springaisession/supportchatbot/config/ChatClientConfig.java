package com.baeldung.springaisession.supportchatbot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.session.compaction.SlidingWindowCompactionStrategy;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.tool.SessionEventTools;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires Spring AI Session into the {@link ChatClient} used by the support
 * chatbot.
 *
 * <p>
 * {@code SessionService} is auto-configured by
 * {@code spring-ai-starter-session-jdbc} (backed by
 * {@code JdbcSessionRepository}), so we only need to build the advisor and
 * register the recall tool on top of it.
 */
@Configuration
public class ChatClientConfig {

    /**
     * Compacts a ticket's history once it passes 20 turns, keeping the most recent
     * 10 events. An event is a single message, so 10 events is roughly the last 5
     * turns (user message + assistant reply). Older events are archived, not
     * deleted, and remain searchable through {@link SessionEventTools}.
     */
    @Bean
    SessionMemoryAdvisor sessionMemoryAdvisor(SessionService sessionService) {
        return SessionMemoryAdvisor.builder(sessionService)
            .compactionTrigger(new TurnCountTrigger(20))
            .compactionStrategy(SlidingWindowCompactionStrategy.builder()
                .maxEvents(10)
                .build())
            .build();
    }

    /**
     * Exposes the {@code conversation_search} tool so the model can look up a
     * detail a customer mentioned earlier in the ticket, even after compaction.
     */
    @Bean
    SessionEventTools sessionEventTools(SessionService sessionService) {
        return SessionEventTools.builder(sessionService)
            .build();
    }

    @Bean
    ChatClient chatClient(ChatModel chatModel, SessionMemoryAdvisor sessionMemoryAdvisor, SessionEventTools sessionEventTools) {
        return ChatClient.builder(chatModel)
            .defaultSystem("""
                You are a helpful customer support agent. Use the conversation_search tool
                if you need to recall a detail the customer mentioned earlier in this ticket
                that is no longer in the visible conversation history.
                """)
            .defaultAdvisors(sessionMemoryAdvisor)
            .defaultTools(sessionEventTools)
            .build();
    }
}
