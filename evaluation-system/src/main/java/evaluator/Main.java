package evaluator;

/**
 * Entry point of the evaluation system.
 */
public class EvaluationSystemMain {
    public static void main(String[] args) {
        // Command-line arguments with default values.
        // Usage:
        // java Main <SCENARIO> <REQUESTS> <FLOORS> <DELAY_MS>

        String scenario = args.length > 0 ? args[0] : "MORNING_RUSH";
        int numRequests = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        int totalFloors = args.length > 2 ? Integer.parseInt(args[2]) : 10;
        int delayMs     = args.length > 3 ? Integer.parseInt(args[3]) : 500;

        System.out.println("=== EVALUATION AND TESTING SYSTEM ===");
        System.out.println("Scenario: " + scenario + " | Requests: " + numRequests + " | Floors: " + totalFloors);

        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        runner.runScenario(scenario, numRequests, totalFloors, delayMs);
    }
}
