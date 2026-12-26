package com.baeldung.springai.oracle;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.baeldung.springai.oracle.service.OciGenAiService;

@SpringBootTest
class OciGenAiServiceLiveTest {
    private static final Logger logger = LoggerFactory.getLogger(OciGenAiServiceLiveTest.class);

    @Autowired
    private OciGenAiService ociGenAiService;

    @Test
    void whenAskingQuestion_thenLogsChatResponse() {
        String response = ociGenAiService.ask(
            "Briefly explain what Oracle Cloud Infrastructure Generative AI is."
        );

        logger.info("OCI ChatModel response:\n{}", response);
        assertThat(response).isNotBlank();
    }

    @Test
    void whenStreamingQuestion_thenLogsChunks() {
        StringBuilder fullResponse = new StringBuilder();

        ociGenAiService.askStream("List three key benefits of cloud computing.")
            .doOnNext(chunk -> {
                logger.info("Received chunk: {}", chunk);
                fullResponse.append(chunk);
            })
            .blockLast();

        assertThat(fullResponse.toString()).isNotBlank();
    }

    @Test
    void whenGeneratingEmbedding_thenMatchesConfiguredDimensions() {
        float[] embedding = ociGenAiService.generateEmbedding(
            "Spring AI integrates with Oracle Cloud Infrastructure."
        );

        logger.info("Generated embedding vector with {} dimensions. First 5 values: {}",
            embedding.length, Arrays.copyOf(embedding, Math.min(5, embedding.length)));
        assertThat(embedding).hasSize(1024);
    }
}
