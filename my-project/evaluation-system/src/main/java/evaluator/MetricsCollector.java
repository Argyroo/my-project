package evaluator;

public class MetricsCollector {
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;
    private long totalResponseTimeMs;
    private long estimatedWaitSamples;
    private long totalEstimatedWaitSec;

    /** Καταγράφει επιτυχημένη κλήση χωρίς εκτίμηση χρόνου αναμονής. */
    public synchronized void recordSuccess(long responseTimeMs) {
        recordSuccessInternal(responseTimeMs, null);
    }

    /** Καταγράφει επιτυχημένη κλήση μαζί με εκτίμηση χρόνου αναμονής. */
    public synchronized void recordSuccess(
            long responseTimeMs, int estimatedWaitSec) {
        recordSuccessInternal(responseTimeMs, estimatedWaitSec);
    }

    /** Καταγράφει αποτυχημένη κλήση. */
    public synchronized void recordFailure() {
        totalRequests++;
        failedRequests++;
    }

    // Εσωτερική βοηθητική μέθοδος για έλεγχο εγκυρότητας και ενημέρωση των μετρητών
    private void recordSuccessInternal(
            long responseTimeMs, Integer estimatedWaitSec) {
        if (responseTimeMs < 0) {
            throw new IllegalArgumentException(
                    "Response time must not be negative.");
        }
        if (estimatedWaitSec != null && estimatedWaitSec < 0) {
            throw new IllegalArgumentException(
                    "Estimated waiting time must not be negative.");
        }
        totalRequests++;
        successfulRequests++;
        totalResponseTimeMs += responseTimeMs;
        if (estimatedWaitSec != null) {
            estimatedWaitSamples++;
            totalEstimatedWaitSec += estimatedWaitSec;
        }
    }

    /** Εκτυπώνει τη συνολική αναφορά αποτελεσμάτων για το σενάριο αξιολόγησης. */
    public synchronized void printReport(String scenarioName) {
        System.out.println("\n==========================================");
        System.out.println("EVALUATION RESULTS (" + scenarioName + ")");
        System.out.println("==========================================");
        System.out.println("Total requests         : " + totalRequests);
        System.out.println("Successful assignments : " + successfulRequests);
        System.out.println("Failed requests        : " + failedRequests);
        if (successfulRequests > 0) {
            double averageResponseMs =
                    (double) totalResponseTimeMs / successfulRequests;
            System.out.printf(
                    "Mean successful API response time: %.2f ms%n",
                    averageResponseMs);
        } else {
            System.out.println(
                    "Mean successful API response time: unavailable");
        }
        if (estimatedWaitSamples > 0) {
            double averageEstimatedWaitSec =
                    (double) totalEstimatedWaitSec / estimatedWaitSamples;
            System.out.printf(
                    "Mean estimated waiting time: %.2f sec (%d samples)%n",
                    averageEstimatedWaitSec, estimatedWaitSamples);
        } else {
            System.out.println(
                    "Mean estimated waiting time: unavailable");
        }
        System.out.println("==========================================\n");
    }
}
