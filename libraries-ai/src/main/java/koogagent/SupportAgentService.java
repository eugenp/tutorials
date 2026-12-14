package koogagent;

@Service
public class SupportAgentService {
    private final PromptExecutor promptExecutor;

    public SupportAgentService(PromptExecutor promptExecutor) {
        this.promptExecutor = promptExecutor;
    }

    public String ask(String message) {
        var agent = AIAgent.builder()
          .promptExecutor(promptExecutor)
          .llmModel(OpenAIModels.Chat.GPT5Nano)
          .systemPrompt("We provide concise customer support.")
          .build();
        return agent.run(message);
    }
}
