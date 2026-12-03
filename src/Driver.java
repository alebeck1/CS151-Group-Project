import javax.swing.*;
import java.util.List;

/**
 * Class for driving the program.
 */
public class Driver {
    /**
     * Main
     * @param args a string of arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            QuerySession model = new  QuerySession();
            OllamaClient ollamaClient = new OllamaClient();
            MainView view = new MainView(model);

            List<LLMStrategy> llmStrategies = List.of(new LlamaStrategy(ollamaClient),
                    new GemmaStrategy(ollamaClient), new QwenStrategy(ollamaClient));

            LLMController controller = new LLMController(view, model, llmStrategies);
            view.setVisible(true);
        });
    }
}
