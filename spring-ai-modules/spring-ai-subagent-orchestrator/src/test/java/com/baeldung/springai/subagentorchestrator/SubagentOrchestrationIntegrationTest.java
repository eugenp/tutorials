package com.baeldung.springai.subagentorchestrator;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springaicommunity.agent.tools.task.claude.ClaudeSubagentReferences;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
class SubagentOrchestrationIntegrationTest {

    @Value("${agent.tasks.paths}")
    private List<Resource> agentPaths;

    @Test
    void givenSubagentDefinitions_whenLoadingSubagents_thenReferencesAreCreated() {

        var references = ClaudeSubagentReferences
            .fromResources(agentPaths);

        assertThat(references).isNotNull();
    }
}
