package evaluator;

public class Main {
    public static void main(String[] args) {
        // Παράμετροι γραμμής εντολών (με προεπιλεγμένες τιμές στην περίπτωση που δεν δοθούν)
        // Χρήση: java Main <ΣΕΝΑΡΙΟ> <ΠΛΗΘΟΣ_ΚΛΗΣΕΩΝ> <ΟΡΟΦΟΙ> <ΚΑΘΥΣΤΕΡΗΣΗ_MS>
        String scenario = args.length > 0 ? args[0] : "MORNING_RUSH";
        int numRequests = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        int totalFloors = args.length > 2 ? Integer.parseInt(args[2]) : 10;
        int delayMs     = args.length > 3 ? Integer.parseInt(args[3]) : 500;

        System.out.println("=== ΣΥΣΤΗΜΑ ΔΟΚΙΜΩΝ ΚΑΙ ΑΞΙΟΛΟΓΗΣΗΣ ===");
        System.out.println("Σενάριο: " + scenario + " | Κλήσεις: " + numRequests + " | Όροφοι: " + totalFloors);

        EvaluatorClient client = new EvaluatorClient("localhost", 8080);
        MetricsCollector metrics = new MetricsCollector();
        ScenarioRunner runner = new ScenarioRunner(client, metrics);

        runner.runScenario(scenario, numRequests, totalFloors, delayMs);
    }
}
