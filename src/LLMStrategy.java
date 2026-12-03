import java.util.concurrent.CompletableFuture;

/**
 * Interface for the different LLM strategies.
 */
public interface LLMStrategy {
    /**
     * Getter for the display name of the LLM.
     * @return the display name
     */
    String getDisplayName();

    /**
     * Will send a question to the LLM to generate a response.
     * @param question the question being sent to the LLM
     * @return the LLM's response to the question
     */
    CompletableFuture<LLMResponse> generate(String question);
}
