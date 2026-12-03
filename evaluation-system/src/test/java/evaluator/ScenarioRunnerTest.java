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

    @Test
    void testRunScenario_WithZeroRequests() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertDoesNotThrow(() -> {
            runner.runScenario("MORNING RUSH", 0, 10, 0);
        }, "Η εκτέλεση με μηδενικές αιτήσεις πρέπει να λειτουργεί κανονικά");
    }

    @Test
    void testRunScenario_WithInvalidFloorCount() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertThrows(IllegalArgumentException.class, () -> {
            runner.runScenario("MORNING RUSH", 1, 1, 0);
        }, "Η εκτέλεση με λιγότερους από 2 ορόφους πρέπει να αποτύχει");
    }

    @Test
    void testRunScenario_WithNegativeDelay() {
        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        assertThrows(IllegalArgumentException.class, () -> {
            runner.runScenario("MORNING RUSH", 1, 10, -1);
        }, "Η εκτέλεση με αρνητική καθυστέρηση πρέπει να αποτύχει");
    }
}
