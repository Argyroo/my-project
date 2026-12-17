package evaluator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ScenarioRunnerTest {

    @Test
    void testRunScenario_MorningRush_ExecutesSuccessfully() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertDoesNotThrow(() -> {
            runner.runScenario("MORNING RUSH", 2, 10, 0);
        }, "Morning rush scenario should execute successfully.");
    }

    @Test
    void testRunScenario_OtherScenario_ExecutesSuccessfully() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertDoesNotThrow(() -> {
            runner.runScenario("PEAK_HOURS", 2, 10, 0);
        }, "Alternative scenarios should execute successfully.");
    }

    @Test
    void testRunScenario_WithZeroRequests() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertDoesNotThrow(() -> {
            runner.runScenario("MORNING RUSH", 0, 10, 0);
        }, "Execution with zero requests should succeed.");
    }

    @Test
    void testRunScenario_WithInvalidFloorCount() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertThrows(IllegalArgumentException.class, () -> {
            runner.runScenario("MORNING RUSH", 1, 1, 0);
        }, "Execution with fewer than two floors should fail.");
    }

    @Test
    void testRunScenario_WithNegativeDelay() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertThrows(IllegalArgumentException.class, () -> {
            runner.runScenario("MORNING RUSH", 1, 10, -1);
        }, "Execution with negative delay should fail.");
    }
}
