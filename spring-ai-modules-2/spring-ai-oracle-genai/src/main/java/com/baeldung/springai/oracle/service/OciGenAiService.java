package com.baeldung.springai.oracle.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

@Service
public class OciGenAiService {
    private final ChatModel chatModel;
    private final EmbeddingModel embeddingModel;

    public OciGenAiService(ChatModel chatModel, EmbeddingModel embeddingModel) {
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
    }

    public String ask(String question) {
        return chatModel.call(new Prompt(question))
            .getResult()
            .getOutput()
            .getText();
    }

    public Flux<String> askStream(String question) {
        return chatModel.stream(new Prompt(question))
            .mapNotNull(response -> response.getResult() != null
                && response.getResult().getOutput() != null
                ? response.getResult().getOutput().getText()
                : null);
    }

    public float[] generateEmbedding(String text) {
        return embeddingModel.embed(text);
    }
}
