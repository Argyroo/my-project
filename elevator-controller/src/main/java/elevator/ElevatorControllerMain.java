package elevator;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ElevatorControllerMain {
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final String CENTRAL_BASE_URL = "http://localhost:8080/api/v1/elevators/";

    /**
     * Ανακτά το συνολικό πλήθος ορόφων του κτιρίου
     * από το Κεντρικό Σύστημα Ελέγχου μέσω REST API.
     *
     * @return το συνολικό πλήθος ορόφων
     * @throws IOException          σε περίπτωση αποτυχίας επικοινωνίας
     * @throws InterruptedException σε περίπτωση διακοπής
     */
    private static int getTotalFloors()
            throws IOException, InterruptedException {

        // Δημιουργία της διεύθυνσης του endpoint διαμόρφωσης.
        URI config = URI.create(CENTRAL_BASE_URL)
                .resolve("/api/v1/system/config");

        // Δημιουργία HTTP GET αιτήματος.
        HttpRequest request = HttpRequest.newBuilder(config)
                .timeout(java.time.Duration.ofSeconds(5))
                .GET()
                .build();

        // Αποστολή αιτήματος στο κεντρικό σύστημα.
        HttpResponse<String> response = HTTP_CLIENT.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        // Έλεγχος επιτυχούς επικοινωνίας.
        if (response.statusCode() != 200) {
            throw new IOException(
                    "Configuration HTTP " + response.statusCode());
        }

        // Εξαγωγή του totalFloors από την απάντηση JSON.
        var match = java.util.regex.Pattern.compile(
                "\"totalFloors\"\\s*:\\s*([1-9][0-9]{0,2})\\s*(?=[,}])")
                .matcher(response.body());

        if (!match.find()) {
            throw new IOException(
                    "Invalid or missing totalFloors");
        }

        int count = Integer.parseInt(match.group(1));

        // Έλεγχος σύμφωνα με τις απαιτήσεις της εργασίας.
        if (count < 3 || count > 200) {
            throw new IOException(
                    "Expected 3 to 200 floors, received " + count);
        }

        return count;
    }

    public static void main(String[] args) {
        // Έλεγχος αν δόθηκε elevator ID
        if (args.length == 0) {
            System.out.println("Please provide elevator ID");
            return;
        }

        // Λήψη αναγνωριστικού από τη γραμμή εντολων
        String elevatorID = args[0].toUpperCase(Locale.ROOT);

        // Έλεγχος εγκυρότητας αναγνωριστικού
        if (!elevatorID.matches("[A-Ta-t]")) {
            System.out.println("Invalid elevator ID");
            return;
        }

        // Αυτόματος υπολογισμός θύρας: A=8081, B=8082, C=8083... αν δεν δοθεί 2ο όρισμα
        int defaultPort = 8081 + (elevatorID.charAt(0) - 'A');
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : defaultPort;

        // Ανάκτηση της διαμόρφωσης του κτιρίου από το Κεντρικό Σύστημα Ελέγχου.
        final int totalFloors;

        try {
            totalFloors = getTotalFloors();

        } catch (IOException e) {
            System.err.println(
                "Cannot load building configuration: " + e);

            return;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println("Configuration request interrupted");

            return;
        }

        // Ο τελευταίος όροφος είναι το πλήθος
        // των ορόφων μείον ένα.
        int lastFloor = totalFloors - 1;

        // Δημιουργία αντκειμένου ανελκυστήρα με δθναμικη διαμόρφωση χώρων
        ElevatorActions elevator = new ElevatorActions(elevatorID, 0, 0, lastFloor);

        // Εμφάνιση της διαμόρφωσης.
        System.out.println(
                "Elevator " + elevatorID
                        + " | floors 0-" + lastFloor);

        // Εμφάνιση αρχικής κατάστασης ανελκυστήρα
        elevator.displayStatus();

        // Δημιουργια αντικειμένου elevator server
        ElevatorServer server = new ElevatorServer(port, elevator);

        // Εκκίνηση server
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start elevator server" + e.getMessage());
        }
        // Χρονοδιακόπτης κίνησης: εκτελεί 1 βήμα (1 όροφο ή άνοιγμα/κλείσιμο θυρών) ανά
        // 1 δευτερόλεπτο
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int previousFloor = elevator.getCurrentfloor();
                elevator.step();
                int currentFloor = elevator.getCurrentfloor();

                if (previousFloor != currentFloor) {
                    System.out.println("[Elevator " + elevatorID + "] Moved to floor: " + currentFloor
                            + " | Status: " + elevator.getStatus() + " | Doors: " + elevator.getDoorState());
                    notifyCentralFloorUpdate(elevatorID, currentFloor);
                }
            } catch (Exception e) {
                System.err.println("Error during elevator step: " + e.getMessage());
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    private static void notifyCentralFloorUpdate(String elevatorId, int newFloor) {
        String json = String.format("{\"floor\": %d}", newFloor);
        URI uri = URI.create(CENTRAL_BASE_URL + elevatorId + "/floor");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .exceptionally(ex -> {
                    System.err.println(
                            "[Elevator " + elevatorId + "] Failed to update central floor: " + ex.getMessage());
                    return null;
                });
    }
}
