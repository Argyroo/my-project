package evaluator;

import java.util.logging.Logger;

/**
 * Entry point of the evaluation system.
 */
public final class EvaluationSystemMain {

    private static final Logger logger = Logger.getLogger(EvaluationSystemMain.class.getName());

    private static final String DEFAULT_SCENARIO = "MORNING_RUSH";
    private static final int DEFAULT_NUM_REQUESTS = 10;
    private static final int DEFAULT_TOTAL_FLOORS = 10;
    private static final int DEFAULT_DELAY_MS = 500;
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;

    private EvaluationSystemMain() {
    }

    public static void main(String[] args) {
        // Usage: java evaluator.EvaluationSystemMain <SCENARIO> <REQUESTS> <FLOORS> <DELAY_MS>
        String scenario = args.length > 0 && !args[0].isBlank()
                ? args[0].trim()
                : DEFAULT_SCENARIO;

        final int numRequests;
        final int totalFloors;
        final int delayMs;

        try {
            numRequests = args.length > 1 ? parseMinInt(args[1], 0, "numRequests") : DEFAULT_NUM_REQUESTS;
            totalFloors = args.length > 2 ? parseMinInt(args[2], 2, "totalFloors") : DEFAULT_TOTAL_FLOORS;
            delayMs = args.length > 3 ? parseMinInt(args[3], 0, "delayMs") : DEFAULT_DELAY_MS;
        } catch (IllegalArgumentException ex) {
            System.err.println("Invalid argument: " + ex.getMessage());
            printUsage();
            return;
        }

        System.out.println("=== EVALUATION AND TESTING SYSTEM ===");
        System.out.printf("Scenario: %s | Requests: %d | Floors: %d | Delay: %dms%n",
                scenario, numRequests, totalFloors, delayMs);
        logger.info(() -> String.format("Target controller: %s:%d", DEFAULT_HOST, DEFAULT_PORT));

        EvaluatorClient client = new EvaluatorClient(DEFAULT_HOST, DEFAULT_PORT);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        runner.runScenario(scenario, numRequests, totalFloors, delayMs);
    }

    private static int parseMinInt(String raw, int minValue, String name) {
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < minValue) {
                throw new IllegalArgumentException(name + " must be >= " + minValue);
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be a valid integer: " + raw, ex);
        }
    }

    private static void printUsage() {
        System.err.println("Usage: java evaluator.EvaluationSystemMain <SCENARIO> <REQUESTS> <FLOORS> <DELAY_MS>");
    }
} 
