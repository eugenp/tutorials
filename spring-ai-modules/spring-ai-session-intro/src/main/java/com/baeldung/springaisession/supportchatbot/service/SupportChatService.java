package com.baeldung.springaisession.supportchatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Handles a single message exchange for a support ticket.
 *
 * <p>
 * The ticket id is used directly as the Spring AI Session session id.
 * {@link SessionMemoryAdvisor} looks up a session with that id on every call
 * and transparently creates one the first time it's seen (see
 * {@code SessionMemoryAdvisor.before()}), so no separate session-creation step
 * or id-mapping table is needed here — the ticket id already <em>is</em> the
 * session id.
 */
@Service
public class SupportChatService {

    private final ChatClient chatClient;

    public SupportChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * Sends {@code message} on behalf of {@code ticketId}. The first call for a
     * given ticket creates its session; every later call resumes the same
     * conversation while the app is running. The default datasource in
     * {@code application.yml} is in-memory H2, so sessions are not kept on disk and
     * are lost on restart.
     */
    public String ask(String ticketId, String message) {
        return chatClient.prompt()
            .user(message)
            .advisors(a -> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, ticketId))
            .toolContext(Map.of(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, ticketId))
            .call()
            .content();
    }
}
