package controller;

public class CentralControllerMain {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Χρήση: java controller.CentralControllerMain <num_elevators> <num_floors>");
            System.exit(1);
        }
        try {
            int numbElevators = Integer.parseInt(args[0]);
            int maxFloors = Integer.parseInt(args[1]);

            System.out.println(
                    "Εκκίνηση Κεντρικού Ελέγχου με " + numbElevators + " ανελκυστήρες και " + maxFloors + " ορόφους.");

            // Αρχικοποίηση Tracker και Υπηρεσίας
            ElevatorTracker tracker = new ElevatorTracker(numbElevators, maxFloors);
            CentralService centralService = new CentralService(tracker, maxFloors);

            // Εκκίνηση REST API (ή ενσωματωμένου server)
            RestApiController.startServer(centralService, tracker);
        } catch (NumberFormatException e) {
            System.err.println("Σφάλμα: Οι παράμετροι πρέπει να είναι ακέραιοι αριθμοί.");
            System.exit(1);
        } catch (IllegalArgumentException e) {
            // Πιάνει τα validation errors από τον constructor του ElevatorTracker
            System.err.println("Σφάλμα παραμέτρων: " + e.getMessage());
            System.exit(1);
        }
    }
}
