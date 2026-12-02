import java.util.concurrent.CompletableFuture;

public class GemmaStrategy implements LLMStrategy {
    private final OllamaClient ollamaClient;

    public GemmaStrategy(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    @Override
    public String getDisplayName() {
        return "Gemma";
    }

    @Override
    public CompletableFuture<LLMResponse> generate(String question) {
        long startTime = System.currentTimeMillis();
        return ollamaClient.generate("gemma3:1b", question).thenApply(text -> {
            long responseTime =  System.currentTimeMillis() - startTime;
            return (new LLMResponse(getDisplayName(), text, ResponseStatus.SUCCESS, responseTime, ""));
        });
    }
}
