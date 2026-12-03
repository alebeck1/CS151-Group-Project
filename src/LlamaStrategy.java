import java.util.concurrent.CompletableFuture;
/**
 * @version 2.0
 * @author Micael Colon/Aidan Lebeck
 * Concrete implementation of the LLMStrategy for the Llama LLM.
 */
public class LlamaStrategy implements LLMStrategy{
    private final OllamaClient ollamaClient;

    /**
     * Getter for the display name of the LLM.
     * @return the name of the LLM, "Llama"
     */
    @Override
    public String getDisplayName() {
            return "Llama";
        }

    /**
     * Constructor
     * Stores the OllamaClient for communication with Ollama.
     * @param ollamaClient the used for communication with Ollama
     */
    public LlamaStrategy(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    /**
     * Sends a question to Llama for it to generate a response to.
     * @param question the question to be sent to the LLM
     * @return A CompletableFuture which has the LLM's response to the question
     */
    @Override
    public CompletableFuture<LLMResponse> generate(String question) {
        long startTime = System.currentTimeMillis();
        return ollamaClient.generate("llama3.2:1b", question).thenApply(text -> {
            long responseTime =  System.currentTimeMillis() - startTime;
            return (new LLMResponse(getDisplayName(), text, ResponseStatus.SUCCESS, responseTime, ""));
        });

    }

}

