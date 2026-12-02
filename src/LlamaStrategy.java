import java.util.concurrent.CompletableFuture;
/**
 * @version 1.0
 * @author Micael Colon/
 * */

public abstract class LlamaStrategy implements LLMStrategy{
        private final OllamaClient ollamaClient;

        public LlamaStrategy(OllamaClient ollamaClient) {
            this.ollamaClient = ollamaClient;
        }

        @Override
        public CompletableFuture<LLMResponse> generate(String question) {
            long startTime = System.currentTimeMillis();
            return ollamaClient.generate()
        }

}

