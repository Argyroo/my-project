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
        }, "To MORNING RUSH prepei na ektelenetai omala");
    }

    @Test
    void testRunScenario_OtherScenario_ExecutesSuccessfully() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertDoesNotThrow(() -> {
            runner.runScenario("PEAK_HOURS", 2, 10, 0);
        }, "Ta alla senaria prepei na ektelountai kanonika");
    }
}
