import java.util.concurrent.CompletableFuture;


/**
 * A mock implementation of LLMStrategy for JUnit tests.
 * Returns a set response.
 */
public class MockLLMStrategy implements LLMStrategy {
    private final String name;
    private final CompletableFuture<LLMResponse> result;


    /**
     * Constructor for the mock strategy.
     * @param name the name of the mock strategy
     * @param result response of the mock strategy
     */
    public MockLLMStrategy(String name, CompletableFuture<LLMResponse> result) {
        this.name = name;
        this.result = result;
    }


    /**
     * Getter for the display name.
     * @return the display name
     */
    @Override
    public String getDisplayName() {
        return name;
    }


    /**
     * Returns a set response.
     * @param question the question
     * @return the set simulated response
     */
    @Override
    public CompletableFuture<LLMResponse> generate(String question) {
        return result;
    }
}
