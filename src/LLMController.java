import java.util.List;
import java.util.concurrent.CompletableFuture;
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
     *      But I thought it useful incase the controller later needs to modify these.
     * */
    private MainView view;
    private QuerySession model;
    private List<LLMStrategy> strategies;

    public LLMController(MainView v, QuerySession m, List<LLMStrategy> strat) {
        view = v;
        strategies = strat;
        model = m;


        view.getSubmitButton().addActionListener(e -> {
           createResponses(view.getPromptField().getText());
        });
    }

    public LLMController(QuerySession m, List<LLMStrategy> strat) {
        view = null;
        strategies = strat;
        model = m;
    }

    public void createResponses(String question) {
        if((question != null) && question.length() != 0) {
            model.startQuery(question);
            for(int i = 0; i < strategies.size(); i++) {
                LLMStrategy strategy = strategies.get(i);
                String LLMName = strategy.getDisplayName();
                model.updateResponse(LLMName, new LLMResponse(LLMName,"",ResponseStatus.RUNNING,
                        0,""));
                Long startTime = System.currentTimeMillis();
                //the portion (copy/paste) given by the assignment
                strategy.generate(question)
                        .orTimeout(120, TimeUnit.SECONDS)
                        .thenAccept(response -> {
                            long time = System.currentTimeMillis() - startTime;
                            LLMResponse result;
                            if(response == null || response.getText() == null) {
                                result = new LLMResponse(LLMName,"", ResponseStatus.INVALID_RESPONSE,
                                        time,"Empty Response Received");
                            } else {
                                result = response;
                            }
                            model.updateResponse(
                                    LLMName,
                                    result);
                        })
                        .exceptionally(error -> {
                            long time = System.currentTimeMillis() - startTime;
                            LLMResponse result;
                            Throwable err = error;
                            while(err.getCause() != null) {
                                err = err.getCause();
                            }
                            if(err instanceof java.util.concurrent.TimeoutException) {
                                result = new LLMResponse(LLMName,"",
                                        ResponseStatus.TIMEOUT,time,err.getMessage());
                            } else {
                                result = new LLMResponse(LLMName,"",
                                        ResponseStatus.FAILED,time,err.getMessage());
                            }
                            model.updateResponse(LLMName,result);
                            return null;
                        });
            }
        }
    }


}