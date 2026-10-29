public class MetricsCollector {
    private int totalRequests = 0;
    private int successfulRequests = 0;
    private int failedRequests = 0;
    private long totalResponseTimeMs = 0;
    private long totalEstimatedWaitSec = 0;

    public void recordSuccess(long responseTimeMs, int estimatedWaitSec) {
        totalRequests++;
        successfulRequests++;
        totalResponseTimeMs += responseTimeMs;
        totalEstimatedWaitSec += estimatedWaitSec;
    }

    public void recordFailure() {
        totalRequests++;
        failedRequests++;
    }

    public void printReport(String scenarioName) {
        System.out.println("\n==========================================");
        System.out.println("   ΑΠΟΤΕΛΕΣΜΑΤΑ ΑΞΙΟΛΟΓΗΣΗΣ (" + scenarioName + ")");
        System.out.println("==========================================");
        System.out.println("Συνολικές Κλήσεις Επιβατών : " + totalRequests);
        System.out.println("Επιτυχείς Αναθέσεις        : " + successfulRequests);
        System.out.println("Αποτυχημένες Κλήσεις       : " + failedRequests);

        if (successfulRequests > 0) {
            double avgResponseMs = (double) totalResponseTimeMs / successfulRequests;
            double avgWaitSec = (double) totalEstimatedWaitSec / successfulRequests;
            System.out.printf("Μέσος Χρόνος Απόκρισης API : %.2f ms%n", avgResponseMs);
            System.out.printf("Μέσος Χρόνος Αναμονής      : %.2f sec%n", avgWaitSec);
        }
        System.out.println("==========================================\n");
    }
}
