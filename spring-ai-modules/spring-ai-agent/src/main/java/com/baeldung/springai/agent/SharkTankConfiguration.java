package com.baeldung.springai.agent;

import com.baeldung.springai.agent.Offers.Offer;
import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.SelectionPolicy;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.checkpoint.CheckpointFeature;
import org.springframework.ai.agent.checkpoint.InMemoryCheckpointStore;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
class SharkTankConfiguration {

    private static final String SHARK_PROMPT_TEMPLATE = """
        You're %s, a shark who listens to founders pitch their businesses.
        Your personality can be described as: %s
        If you decide to invest, you offer an investment amount in USD
        and the equity percentage you want in return.
        """;

    private final ChatClient.Builder chatClientBuilder;

    SharkTankConfiguration(ChatClient.Builder chatClientBuilder) {
        this.chatClientBuilder = chatClientBuilder;
    }

    @Bean
    Node<String, Offers> sharks() {
        return AgentNodes.parallel(
            "sharks",
            List.of(
                createShark("Bruce", "You're cautious and only back products that make people safer."),
                createShark("Diana", "You value honesty and back founders with a mission."),
                createShark("Tony", "You're a brilliant engineer who only backs impressive tech.")),
            SelectionPolicy.all(),
            Offers::new,
            Offers.class);
    }

    @Bean
    Node<String, String> host() {
        ChatClient chatClient = chatClientBuilder.clone()
            .defaultSystem("""
                You're a dramatic narrator of a show where founders pitch to sharks.
                Wrap up the episode concisely.
                """)
            .build();
        return AgentNodes.subAgent("host", ChatClientAgent.of(chatClient));
    }

    @Bean
    Agent<String, String> sharkTankAgent(Node<String, Offers> sharks, Node<String, String> host) {
        var sharkTankGraph = Graph.sequence()
            .inputType(String.class)
            .then(AgentNodes.contributeMessage("pitch", String.class, UserMessage::new))
            .transform(pitch -> "Make your decision on this pitch.")
            .then(sharks)
            .then(AgentNodes.contributeMessage("offers", Offers.class,
                offers -> new AssistantMessage("The sharks made these offers: " + offers)))
            .then(AgentNodes.interrupt("founder-decision", Offers.class, FounderDecision.class,
                sharkOffers -> sharkOffers))
            .transform(FounderDecision::reply)
            .then(host)
            .build();

        return GraphAgent.builder(sharkTankGraph)
            .enable(new CheckpointFeature(new InMemoryCheckpointStore()))
            .build();
    }

    private Node<String, Offer> createShark(String name, String personality) {
        ChatClient chatClient = chatClientBuilder.clone()
            .defaultSystem(SHARK_PROMPT_TEMPLATE.formatted(name, personality))
            .build();
        return AgentNodes.subAgent(name, ChatClientAgent.of(chatClient, Offer.class));
    }
}