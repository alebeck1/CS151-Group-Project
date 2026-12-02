import javax.swing.*;
import java.util.List;

/**
 * Temporary class just made it for testing the GUI
 */
public class ViewTester {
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
