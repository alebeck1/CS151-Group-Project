import java.util.concurrent.CompletableFuture;

public class QwenStrategy implements LLMStrategy {

    private final OllamaClient ollamaClient;

    public QwenStrategy(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    @Override
    public String getDisplayName() {
        return "Qwen";
    }

    @Override
    public CompletableFuture<LLMResponse> generate(String question) {
        long startTime = System.currentTimeMillis();
        return ollamaClient.generate("qwen3:1.7b", question).thenApply(text -> {
            long responseTime =  System.currentTimeMillis() - startTime;
            return (new LLMResponse(getDisplayName(), text, ResponseStatus.SUCCESS, responseTime, ""));
        });
    }
}
