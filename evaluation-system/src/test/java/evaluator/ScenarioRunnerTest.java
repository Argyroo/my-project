package evaluator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScenarioRunnerTest {

    @Test
    void testRunScenario_MorningRush_ExecutesSuccessfully() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertDoesNotThrow(() -> {
            runner.runScenario("MORNING RUSH", 2, 10, 0);
        }, "To MORNING RUSH πρέπει να εκτελείται κανονικά");
    }

    @Test
    void testRunScenario_OtherScenario_ExecutesSuccessfully() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertDoesNotThrow(() -> {
            runner.runScenario("PEAK_HOURS", 2, 10, 0);
        }, "Τα άλλα σενάρια πρέπει να εκτελούνται κανονικά");
    }
}
