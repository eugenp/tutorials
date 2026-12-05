package com.baeldung.springai.todowritetool;

import static org.assertj.core.api.Assertions.assertThat;

import com.baeldung.springai.todowritetool.config.TodoAgentService;
import com.baeldung.springai.todowritetool.config.TodoAgentService.AskResult;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
class TodoAgentServiceIntegrationTest {

    private static final Logger logger = LoggerFactory.getLogger(TodoAgentServiceIntegrationTest.class);

    @Autowired
    private TodoAgentService todoAgentService;

    @Test
    void whenUserAsksToTrackSteps_thenTodoListIsPopulated() {
        AskResult result = todoAgentService.ask(
            "Track these steps as a todo list: set up the project, "
                + "write the tool, add tests");

        logger.info("Response: {}", result.response());
        logger.info("Todos: {}", result.todos());
        assertThat(result.response()).isNotBlank();
        assertThat(result.todos()).isNotEmpty();
    }
}
