import com.sun.tools.javac.Main;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @version 1.0
 * @author Alexander Fleming
 * Controller for the LLMs, It takes the view and model as parameters so that way it can
 *      get components from view and send it toward the model.
 * I added the List of strategies so that way it can take different kinds/amounts of llmStrategies
 *          but if it's easier it could also just make 3 new LLM Strategies itself.
 * */
public class LLMController {
    /**
     * Doesn't really need these variables, it could just use the parameters
     *      it's given since it doesn't alter them, just accesses them.
     * */
    private MainView view;
    private QuerySession model;
    private List<LLMStrategy> strategies;

    public LLMController(MainView v, QuerySession m, List<LLMStrategy> strat) {
        view = v;
        strategies = strat;
        model = m;


        view.getSubmitButton().addActionListener(e -> {
            String question = view.getPromptField().getText();
            if((question != null) && question.length() != 0) {
                for(int i = 0; i < strategies.size(); i++) {
                    LLMStrategy strategy = strategies.get(i);
                    //the portion given by the assignment
                    strategy.generate(question)
                            //.orTimeout(5, TimeUnit.SECONDS)
                            // Testing with less time restrictions
                            .orTimeout(45, TimeUnit.SECONDS)
                            .thenAccept(response ->
                                    model.updateResponse(
                                            strategy.getDisplayName(),
                                            response)
                            )
                            .exceptionally(error -> {
                                // handle timeout or failure
                                return null;
                            });
                }
            }
        });
    }
}