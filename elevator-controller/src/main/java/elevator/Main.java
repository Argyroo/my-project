package elevator;

import java.io.IOException;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {

        // Ελεγχος αν δοθηκε elevator ID
        if (args.length == 0) {
            System.out.println("Please provide elevator ID");
            return;
        }

        // ληψη αναγνωριστικού από τη γραμμή εντολων
        String elevatorID = args[0];

        // ελεγχος εγκυρότητας αναγνωριστικού
        if (!elevatorID.matches("[A-Ta-t]")) {
            System.out.println("Invalid elevator ID");
            return;
        }

        // μετατροπη elevatorID σε κεφαλαιο
        elevatorID = elevatorID.toUpperCase(Locale.ROOT);

        // Δημιουργία αντκειμένου ανελκυστήρα
        ElevatorActions elevator = new ElevatorActions(elevatorID, 0, 0, 200);

        // εμφάνιση αρχικής κατάστασης ανελκυστήρα
        elevator.displayStatus();

        int port = 8080;

        // Δημιουργια αντικειμένου elevator server
        ElevatorServer server = new ElevatorServer(port, elevator);

        // εκκινηση server
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start elevator server" + e.getMessage());
        }
    }
}
