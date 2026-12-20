package com.baeldung.springaisession.supportchatbot.service;

import java.util.UUID;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.session.compaction.SlidingWindowCompactionStrategy;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the full round trip against a real model — the one thing
 * {@link SessionRecallUnitTest} deliberately doesn't cover, since that test
 * proves the same recall guarantee without needing a model at all.
 *
 * <p>
 * Tagged {@code live} and excluded by the Surefire config in {@code pom.xml},
 * since it calls a real model endpoint and is slow.
 *
 * <p>
 * Run it explicitly with: {@code mvn test -Plive} (requires a running Ollama
 * server with the model configured in {@code application.yml}). It uses its own
 * in-memory database, separate from the app's.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:live-test;DB_CLOSE_DELAY=-1")
@Tag("live")
class SupportChatServiceLiveTest {

    @Autowired
    private SupportChatService supportChatService;

    @Test
    // Four sequential calls to a local (possibly "thinking") model can take minutes
    @Timeout(300)
    void whenOrderNumberIsCompactedAway_thenModelStillRecallsItViaConversationSearch() {
        String ticketId = "TICKET-" + UUID.randomUUID();

        supportChatService.ask(ticketId, "Hi, I'd like help with my order. The order number is ORD-48213.");
        supportChatService.ask(ticketId, "It hasn't shipped yet, can you check the status?");
        supportChatService.ask(ticketId, "Also, is express shipping available for future orders?");

        // The AggressiveCompactionConfig below has already dropped the first turn from
        // the active window by this point — the order number is only recoverable
        // through the conversation_search recall tool.
        String answer = supportChatService.ask(ticketId, "Just to confirm, what order number did I give you earlier?");

        assertThat(answer).contains("ORD-48213");
    }

    @TestConfiguration
    static class AggressiveCompactionConfig {

        /**
         * Compacts after every single turn and keeps only the most recent one, so
         * recall tool usage is exercised almost immediately instead of after 20 real
         * turns.
         */
        @Bean
        @Primary
        SessionMemoryAdvisor aggressiveSessionMemoryAdvisor(SessionService sessionService) {
            return SessionMemoryAdvisor.builder(sessionService)
                .compactionTrigger(new TurnCountTrigger(1))
                .compactionStrategy(SlidingWindowCompactionStrategy.builder()
                    .maxEvents(1)
                    .build())
                .build();
        }
    }
}
