package evaluator;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Objects;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Executes evaluation scenarios and collects performance metrics.
 */
public class ScenarioRunner {

    private static final Logger logger = Logger.getLogger(ScenarioRunner.class.getName());

    private static final Pattern ASSIGNED_ELEVATOR_PATTERN =
            Pattern.compile("\"assignedElevator\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ESTIMATED_WAIT_PATTERN =
            Pattern.compile("\"estimatedArrivalSeconds\"\\s*:\\s*(-?\\d+)");

    private final EvaluatorClient client;
    private final MetricsCollector metrics;
    private final Random random;

    /**
     * Creates a scenario runner.
     *
     * @param client  evaluator client
     * @param metrics metrics collector
     */
    public ScenarioRunner(EvaluatorClient client, MetricsCollector metrics) {
        this(client, metrics, new Random());
    }

    /**
     * Creates a scenario runner with an explicit Random instance (useful for deterministic tests).
     *
     * @param client  evaluator client
     * @param metrics metrics collector
     * @param random  random generator
     */
    public ScenarioRunner(EvaluatorClient client, MetricsCollector metrics, Random random) {
        this.client = Objects.requireNonNull(client, "client must not be null");
        this.metrics = Objects.requireNonNull(metrics, "metrics must not be null");
        this.random = Objects.requireNonNull(random, "random must not be null");
    }

    /**
     * Executes an evaluation scenario.
     *
     * @param scenarioType scenario type
     * @param numRequests  number of requests
     * @param maxFloors    total number of floors
     * @param delayMs      delay between requests in milliseconds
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
            int sourceFloor;
            int destFloor;

            if ("MORNING_RUSH".equalsIgnoreCase(scenarioType)) {
                sourceFloor = 0;
                destFloor = 1 + random.nextInt(maxFloors - 1);
            } else {
                // Random source and destination floors.
                sourceFloor = random.nextInt(maxFloors);
                do {
                    destFloor = random.nextInt(maxFloors);
                } while (destFloor == sourceFloor);
            }

            executeSingleRequest(i, sourceFloor, destFloor);

            if (delayMs > 0 && i < numRequests) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        metrics.printReport(scenarioType);
    }

    private void executeSingleRequest(int requestId, int source, int dest) {
        long startTime = System.currentTimeMillis();
        try {
            logger.fine(() -> "Dispatch request: " + source + " -> " + dest);
            HttpResponse<String> response = client.sendDispatchRequest(source, dest);
            long elapsedMs = System.currentTimeMillis() - startTime;

            int status = response.statusCode();
            String body = response.body() != null ? response.body() : "";

            if (status == 200) {
                String elevator = extractValue(ASSIGNED_ELEVATOR_PATTERN, body, "?");
                int waitSec = extractInt(ESTIMATED_WAIT_PATTERN, body, 0);

                System.out.printf("[Request #%d] Floor %d -> %d | Elevator: %s (Wait: %ds)%n",
                        requestId, source, dest, elevator, waitSec);
                metrics.recordSuccess(elapsedMs, waitSec);
            } else {
                System.err.printf("[Request #%d] HTTP Error %d: %s%n", requestId, status, body);
                metrics.recordFailure();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log(Level.WARNING, "Request interrupted", e);
            metrics.recordFailure();
        } catch (IOException | IllegalArgumentException e) {
            String message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            logger.log(Level.SEVERE, "Request failed: " + message, e);
            System.err.printf("[Request #%d] Request error: %s%n", requestId, message);
            metrics.recordFailure();
        }
    }

    private static String extractValue(Pattern pattern, String json, String fallback) {
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : fallback;
    }

    private static int extractInt(Pattern pattern, String json, int fallback) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return fallback;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}