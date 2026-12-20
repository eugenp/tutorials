package com.baeldung.springaisession.supportchatbot.web;

import com.baeldung.springaisession.supportchatbot.service.SupportChatService;
import com.baeldung.springaisession.supportchatbot.web.dto.TicketMessageRequest;
import com.baeldung.springaisession.supportchatbot.web.dto.TicketMessageResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST entry point. The ticket id in the path is passed unchanged to
 * {@link SupportChatService}, which uses it directly as the Spring AI Session
 * id.
 */
@RestController
@RequestMapping("/tickets")
public class SupportTicketController {

    private final SupportChatService supportChatService;

    public SupportTicketController(SupportChatService supportChatService) {
        this.supportChatService = supportChatService;
    }

    @PostMapping("/{ticketId}/messages")
    public TicketMessageResponse sendMessage(@PathVariable String ticketId, @RequestBody TicketMessageRequest request) {
        String reply = supportChatService.ask(ticketId, request.message());
        return new TicketMessageResponse(ticketId, reply);
    }
}
