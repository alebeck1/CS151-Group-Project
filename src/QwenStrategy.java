import java.util.concurrent.CompletableFuture;

public class QwenStrategy implements LLMStrategy {

    private final OllamaClient ollamaClient;

    /**
     * Constructor
     * Stores the OllamaClient for communication with Ollama.
     * @param ollamaClient the used for communication with Ollama
     */
    public QwenStrategy(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    /**
     * Getter for the display name of the LLM.
     * @return the name of the LLM, "Qwen"
     */
    @Override
    public String getDisplayName() {
        return "Qwen";
    }

    /**
     * Sends a question to Qwen for it to generate a response to.
     * @param question the question to be sent to the LLM
     * @return A CompletableFuture which has the LLM's response to the question
     */
    @Override
    public CompletableFuture<LLMResponse> generate(String question) {
        long startTime = System.currentTimeMillis();
        return ollamaClient.generate("qwen3:1.7b", question).thenApply(text -> {
            long responseTime =  System.currentTimeMillis() - startTime;
            return (new LLMResponse(getDisplayName(), text, ResponseStatus.SUCCESS, responseTime, ""));
        });
    }
}
