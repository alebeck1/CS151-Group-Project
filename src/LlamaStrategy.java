import java.util.concurrent.CompletableFuture;
/**
 * @version 2.0
 * @author Micael Colon/Aidan Lebeck
 * */

public class LlamaStrategy implements LLMStrategy{
        private final OllamaClient ollamaClient;

        public String getDisplayName() {
            return "Llama";
        }

        public LlamaStrategy(OllamaClient ollamaClient) {
            this.ollamaClient = ollamaClient;
        }

        @Override
        public CompletableFuture<LLMResponse> generate(String question) {
            System.out.println("Model generate notified!");
            long startTime = System.currentTimeMillis();
            return ollamaClient.generate("llama3.2:1b", question).thenApply(text -> {
                long responseTime =  System.currentTimeMillis() - startTime;
                return (new LLMResponse(getDisplayName(), text, ResponseStatus.SUCCESS, responseTime, ""));
            });

        }

}

