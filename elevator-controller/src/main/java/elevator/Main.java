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

public class Main {
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final String CENTRAL_BASE_URL = "http://localhost:8080/api/v1/elevators/";

    public static void main(String[] args) {
        // Ελεγχος αν δοθηκε elevator ID
        if (args.length == 0) {
            System.out.println("Please provide elevator ID");
            return;
        }

        // ληψη αναγνωριστικού από τη γραμμή εντολων
        String elevatorID = args[0].toUpperCase(Locale.ROOT);

        // ελεγχος εγκυρότητας αναγνωριστικού
        if (!elevatorID.matches("[A-Ta-t]")) {
            System.out.println("Invalid elevator ID");
            return;
        }

        // Αυτόματος υπολογισμός θύρας: A=8081, B=8082, C=8083... αν δεν δοθεί 2ο όρισμα
        int defaultPort = 8081 + (elevatorID.charAt(0) - 'A');
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : defaultPort;

        // Δημιουργία αντκειμένου ανελκυστήρα
        ElevatorActions elevator = new ElevatorActions(elevatorID, 0, 0, 200);

        // εμφάνιση αρχικής κατάστασης ανελκυστήρα
        elevator.displayStatus();

        // Δημιουργια αντικειμένου elevator server
        ElevatorServer server = new ElevatorServer(port, elevator);

        // εκκινηση server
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
