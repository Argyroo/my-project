package evaluator;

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
    private static final String SCENARIO_MORNING_RUSH = "MORNING_RUSH";

    // Precompiled fallback patterns for JSON extraction without external dependencies.
    private static final Pattern ASSIGNED_ELEVATOR_PATTERN =
            Pattern.compile("\"assignedElevator\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ETA_SECONDS_PATTERN =
            Pattern.compile("\"estimatedArrivalSeconds\"\\s*:\\s*(\\d+)");

    private final EvaluatorClient client;
    private final MetricsCollector metrics;
    private final Random random;

    /**
     * Creates a scenario runner with default randomness.
     *
     * @param client  evaluator client
     * @param metrics metrics collector
     */
    public ScenarioRunner(EvaluatorClient client, MetricsCollector metrics) {
        this(client, metrics, new Random());
    }

    /**
     * Creates a scenario runner with an injectable {@link Random} instance for deterministic tests.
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
     * @param maxFloors    total number of floors (must be at least 2)
     * @param delayMs      delay between requests in milliseconds (must not be negative)
     */
    public void runScenario(String scenarioType, int numRequests, int maxFloors, int delayMs) {
        validateScenarioInputs(numRequests, maxFloors, delayMs);

        logger.info(() -> String.format("Starting scenario: %s (%d requests)", scenarioType, numRequests));

        for (int i = 1; i <= numRequests; i++) {
            int[] floors = pickFloors(scenarioType, maxFloors);
            executeSingleRequest(i, floors[0], floors[1]);

            if (delayMs > 0 && i < numRequests) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warning("Scenario execution interrupted; stopping early.");
                    break;
                }
            }
        }

        metrics.printReport(scenarioType);
    }

    private void validateScenarioInputs(int numRequests, int maxFloors, int delayMs) {
        if (maxFloors < 2) {
            throw new IllegalArgumentException("maxFloors must be at least 2");
        }
        if (numRequests < 0) {
            throw new IllegalArgumentException("numRequests must not be negative");
        }
        if (delayMs < 0) {
            throw new IllegalArgumentException("delayMs must not be negative");
        }
    }

    /**
     * Selects source and destination floors according to the scenario profile.
     * Ground floor is assumed to be 0.
     */
    private int[] pickFloors(String scenarioType, int maxFloors) {
        if (SCENARIO_MORNING_RUSH.equalsIgnoreCase(scenarioType)) {
            int destinationFloor = 1 + random.nextInt(maxFloors - 1);
            return new int[]{0, destinationFloor};
        }

        int sourceFloor = random.nextInt(maxFloors);
        int destinationFloor;
        do {
            destinationFloor = random.nextInt(maxFloors);
        } while (destinationFloor == sourceFloor);

        return new int[]{sourceFloor, destinationFloor};
    }

    /**
     * Executes a single dispatch request and records metrics.
     */
    private void executeSingleRequest(int requestId, int source, int dest) {
        long startTime = System.currentTimeMillis();
        try {
            logger.fine(() -> String.format("Request #%d: dispatch %d -> %d", requestId, source, dest));
            HttpResponse<String> response = client.sendDispatchRequest(source, dest);
            long elapsedMs = System.currentTimeMillis() - startTime;

            int statusCode = response.statusCode();
            String body = response.body();

            if (statusCode == 200) {
                String elevator = extractString(ASSIGNED_ELEVATOR_PATTERN, body, "?");
                int waitSec = extractInt(ETA_SECONDS_PATTERN, body, 0);

                logger.info(() -> String.format(
                        "[Request #%d] Floor %d -> %d | Elevator: %s (Wait: %ds, %dms)",
                        requestId, source, dest, elevator, waitSec, elapsedMs));

                metrics.recordSuccess(elapsedMs, waitSec);
            } else {
                logger.warning(() -> String.format(
                        "[Request #%d] HTTP Error %d: %s",
                        requestId, statusCode, body));
                metrics.recordFailure();
            }
        } catch (Exception e) {
            // Keep broad catch as a safety net for transport/runtime failures while logging with context.
            logger.log(Level.SEVERE, e, () -> String.format("[Request #%d] Dispatch failed", requestId));
            metrics.recordFailure();
        }
    }

    private String extractString(Pattern pattern, String json, String fallback) {
        if (json == null) {
            return fallback;
        }
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : fallback;
    }

    private int extractInt(Pattern pattern, String json, int fallback) {
        if (json == null) {
            return fallback;
        }
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return fallback;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException e) {
            logger.log(Level.WARNING, e, () -> "Failed to parse integer from JSON field: " + matcher.group(1));
            return fallback;
        }
    }
}
