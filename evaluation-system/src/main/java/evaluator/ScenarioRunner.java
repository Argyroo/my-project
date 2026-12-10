package evaluator;

import java.net.http.HttpResponse;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.logging.Logger;

/**
 * Executes evaluation scenarios and collects performance metrics.
 */
public class ScenarioRunner {

    private static final Logger logger =
            Logger.getLogger(ScenarioRunner.class.getName());

    private final EvaluatorClient client;
    private final MetricsCollector metrics;
    private final Random random = new Random();

    /**
     * Creates a scenario runner.
     *
     * @param client evaluator client
     * @param metrics metrics collector
     */
    public ScenarioRunner(EvaluatorClient client, MetricsCollector metrics) {
        this.client = client;
        this.metrics = metrics;
    }

    /**
     * Executes an evaluation scenario.
     *
     * @param scenarioType scenario type
     * @param numRequests number of requests
     * @param maxFloors total number of floors
     * @param delayMs delay between requests in milliseconds
     */
    public void runScenario(String scenarioType, int numRequests, int maxFloors, int delayMs) {
        
        if (maxFloors < 2) {
            throw new IllegalArgumentException("maxFloors must be at least 2");
        }
        if (numRequests < 0) {
            throw new IllegalArgumentException("numRequests must not be negative");
        }
        if (delayMs < 0) {
            throw new IllegalArgumentException("delayMs must not be negative");
        }

        System.out.println("Starting scenario: " + scenarioType + " (" + numRequests + " requests)...");

        for (int i = 1; i <= numRequests; i++) {
            int sourceFloor = 0;
            int destFloor = 1;

            if ("MORNING_RUSH".equalsIgnoreCase(scenarioType)) {
                // All passengers start from the ground floor.
                sourceFloor = 0;
                destFloor = 1 + random.nextInt(maxFloors - 1);
            } else {
                /// Random source and destination floors.
                sourceFloor = random.nextInt(maxFloors);
                do {
                    destFloor = random.nextInt(maxFloors);
                } while (destFloor == sourceFloor);
            }

            executeSingleRequest(i, sourceFloor, destFloor);

            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        metrics.printReport(scenarioType);
    }

    /**
     * Executes a single dispatch request.
     *
     * @param requestId request identifier
     * @param source source floor
     * @param dest destination floor
     */
    private void executeSingleRequest(int requestId, int source, int dest) {
        long startTime = System.currentTimeMillis();
        try {
            logger.info("Dispatch request: " + source + " -> " + dest);
            HttpResponse<String> response = client.sendDispatchRequest(source, dest);
            logger.info("HTTP Status: " + response.statusCode());
            long elapsedMs = System.currentTimeMillis() - startTime;

            if (response.statusCode() == 200) {
                String body = response.body();
                String elevator = extractString(body, "assignedElevator");
                int waitSec = extractInt(body, "estimatedArrivalSeconds");

                System.out.printf("[Request #%d] Floor %d -> %d | Elevator: %s (Wait: %ds)%n",
                        requestId, source, dest, elevator, waitSec);

                metrics.recordSuccess(elapsedMs, waitSec);
            } else {
                System.err.printf("[Request #%d] HTTP Error %d: %s%n",
                        requestId, response.statusCode(), response.body());
                metrics.recordFailure();
            }
        } catch (Exception e) {

            logger.severe("Connection error: " + e.getMessage());

            System.err.printf("[Request #%d] Connection error: %s%n", requestId, e.getMessage());
            metrics.recordFailure();
        }
    }
    
    /**
     * Extracts a string value from a JSON response.
     *
     * @param json json text
     * @param key json key
     * @return extracted value or "?"
     */
    private String extractString(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "?";
    }
    
    /**
     * Extracts an integer value from a JSON response.
     *
     * @param json json text
     * @param key json key
     * @return extracted integer or 0
     */
    private int extractInt(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
