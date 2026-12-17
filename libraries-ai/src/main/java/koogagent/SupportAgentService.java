
package koogagent;

import ai.koog.agents.core.agent.AIAgent;
import ai.koog.prompt.executor.clients.openai.OpenAIModels;
import ai.koog.prompt.executor.model.PromptExecutor;

import org.springframework.stereotype.Service;

@Service
public class SupportAgentService {

    private final PromptExecutor promptExecutor;

    public SupportAgentService(PromptExecutor promptExecutor) {
        this.promptExecutor = promptExecutor;
    }

    public String ask(String message) {

        AIAgent<String, String> agent = AIAgent.<String, String>builder()
          .promptExecutor(promptExecutor)
          .llmModel(OpenAIModels.Chat.GPT5Nano)
          .systemPrompt("We provide concise customer support.")
          .build();

        return agent.run(message);
    }
}
