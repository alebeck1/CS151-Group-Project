import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

public class LLMTests {


    //verifies that the Model mutator updateResponse(...) stores the expected LLMResponse.
    @Test
    public void ModelUpdateVerification() {
        QuerySession q = new QuerySession();
        q.startQuery("No question");
        LLMResponse response = new LLMResponse("Llama", "test", ResponseStatus.SUCCESS,0,"");
        q.updateResponse("Llama",response);
            assertTrue(q.getResponse("Llama").equals(response));
    }

    @Test
    public void observerNotification() throws InterruptedException, InvocationTargetException {
        QuerySession q = new QuerySession();
        q.startQuery("");
        LLMResponseView v = new LLMResponseView("Llama", q);
        q.addObserver(v);
        q.updateResponse("Llama", new LLMResponse("Llama", "test",
                ResponseStatus.SUCCESS, 0, ""));

        //Response View only stores the info in its panel
        //so the info must be derived from there
        //but Response View updates last so program must wait for it to update
        SwingUtilities.invokeAndWait(() -> {
            assertTrue(v.getPanel().getModelName().equals("Llama"));
            assertTrue(v.getPanel().getStatus().equals("SUCCESS"));
            assertTrue(v.getPanel().getResponse().equals("test"));
            assertTrue(v.getPanel().getWaitTime().equals("0 ms"));
        });
    }


    @Test
    public void failure() {
        class MockStrategy implements LLMStrategy {
            @Override
            public String getDisplayName() {
                return "Mock";
            }

            @Override
            public CompletableFuture<LLMResponse> generate(String question) {
                return CompletableFuture.failedFuture(new RuntimeException("Mock failure"));
            }
        }

        QuerySession q = new QuerySession();
        List<LLMStrategy> m = List.of(new MockStrategy());
        LLMController c = new LLMController(q,m);
        c.createResponses("Question doesn't matter");

        LLMResponse r = q.getResponse("Mock");
        assertEquals(ResponseStatus.FAILED,r.getStatus());
    }
    /**
     * Tests that a mock strategy returns SUCCESS for a valid response.
     */
    @Test
    public void testSuccessfulResponse() {
        LLMResponse expected = new LLMResponse("Mock", "Hello World",
                ResponseStatus.SUCCESS, 100, "");


        LLMStrategy strategy = new MockLLMStrategy("Mock", CompletableFuture.completedFuture(expected));
        LLMResponse actual = strategy.generate("Hello").join();


        assertEquals(ResponseStatus.SUCCESS, actual.getStatus());
        assertEquals("Hello World", actual.getText());
    }


    /**
     * Tests MockLLMStrategy being used as an LLMStrategy.
     */
    @Test
    public void testStrategySubstitution() {
        LLMStrategy strategy = new MockLLMStrategy("Mock", CompletableFuture.completedFuture(
                new LLMResponse("Mock", "Hello", ResponseStatus.SUCCESS, 100, "")));
        assertEquals("Mock", strategy.getDisplayName());
    }


    /**
     * Tests that an invalid LLM response is correctly identified.
     */
    @Test
    public void testInvalidResponse() {
        LLMResponse response = new LLMResponse("Mock", "", ResponseStatus.INVALID_RESPONSE,
                100, "Empty Response Received");
        LLMStrategy strategy = new MockLLMStrategy("Mock", CompletableFuture.completedFuture(response));
        LLMResponse actual = strategy.generate("Hello").join();


        assertEquals(ResponseStatus.INVALID_RESPONSE, actual.getStatus());
        assertTrue(actual.getText().isBlank());
    }

    @Test
    public void timeOut() {
        class MockStrategy implements LLMStrategy {
            @Override
            public String getDisplayName() {
                return "Mock";
            }

            @Override
            public CompletableFuture<LLMResponse> generate(String question) {
                return CompletableFuture.supplyAsync(() -> {
                    try {
                        //needs 120 seconds for timeout
                        Thread.sleep(130000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException();
                    }

                    return new LLMResponse("Mock", "Shouldn't go through",
                            ResponseStatus.SUCCESS,130000,"");
                });
            }
        }

        QuerySession q = new QuerySession();
        List<LLMStrategy> m = List.of(new MockStrategy());
        LLMController c = new LLMController(q,m);
        c.createResponses("Question doesn't matter");

        try {
            Thread.sleep(130000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        LLMResponse r = q.getResponse("Mock");
        assertEquals(ResponseStatus.TIMEOUT,r.getStatus());
    }

}