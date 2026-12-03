import java.util.concurrent.CompletableFuture;
/**
 * @version 1.0
 * @author Micael Colon/Aidan Lebeck
 * Concrete implementation of the LLMStrategy for the Gemma LLM.
 */
public class GemmaStrategy implements LLMStrategy {
    private final OllamaClient ollamaClient;

    /**
     * Constructor
     * Stores the OllamaClient for communication with Ollama.
     * @param ollamaClient the used for communication with Ollama
     */
    public GemmaStrategy(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    /**
     * Getter for the display name of the LLM.
     * @return the name of the LLM, "Gemma"
     */
    @Override
    public String getDisplayName() {
        return "Gemma";
    }

    /**
     * Sends a question to Gemma for it to generate a response to.
     * @param question the question to be sent to the LLM
     * @return A CompletableFuture which has the LLM's response to the question
     */
    @Override
    public CompletableFuture<LLMResponse> generate(String question) {
        long startTime = System.currentTimeMillis();
        return ollamaClient.generate("gemma3:1b", question).thenApply(text -> {
            long responseTime =  System.currentTimeMillis() - startTime;
            return (new LLMResponse(getDisplayName(), text, ResponseStatus.SUCCESS, responseTime, ""));
        });
    }
}
