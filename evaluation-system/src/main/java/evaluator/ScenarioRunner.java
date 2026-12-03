package evaluator;

import java.net.http.HttpResponse;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.logging.Logger;

public class ScenarioRunner {

    private static final Logger logger =
            Logger.getLogger(ScenarioRunner.class.getName());

    private final EvaluatorClient client;
    private final MetricsCollector metrics;
    private final Random random = new Random();

    public ScenarioRunner(EvaluatorClient client, MetricsCollector metrics) {
        this.client = client;
        this.metrics = metrics;
    }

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

        System.out.println("Έναρξη σεναρίου: " + scenarioType + " (" + numRequests + " κλήσεις)...");

        for (int i = 1; i <= numRequests; i++) {
            int sourceFloor = 0;
            int destFloor = 1;

            if ("MORNING_RUSH".equalsIgnoreCase(scenarioType)) {
                // Όλοι ξεκινούν από το ισόγειο (0) και πάνε σε έναν τυχαίο όροφο
                sourceFloor = 0;
                destFloor = 1 + random.nextInt(maxFloors - 1);
            } else {
                // Τυχαίοι όροφοι (αφετηρίας και προορισμού)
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

                System.out.printf("[Κλήση #%d] Όροφος %d -> %d | Ανελκυστήρας: %s (Αναμονή: %ds)%n",
                        requestId, source, dest, elevator, waitSec);

                metrics.recordSuccess(elapsedMs, waitSec);
            } else {
                System.err.printf("[Κλήση #%d] Αποτυχία HTTP %d: %s%n",
                        requestId, response.statusCode(), response.body());
                metrics.recordFailure();
            }
        } catch (Exception e) {

            logger.severe("Connection error: " + e.getMessage());

            System.err.printf("[Κλήση #%d] Σφάλμα σύνδεσης: %s%n", requestId, e.getMessage());
            metrics.recordFailure();
        }
    }

    private String extractString(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "?";
    }

    private int extractInt(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
