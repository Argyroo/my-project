package user;

import java.io.IOException;

/**
 * Κύρια κλάση εκκίνησης της διεπαφής χρήστη.
 * Ελέγχει τις παραμέτρους γραμμής εντολών και
 * επαληθεύει τον όροφο εγκατάστασης σύμφωνα με
 * τη διαμόρφωση του κεντρικού συστήματος.
 */
public class UserInterfaceMain {

    private UserInterfaceMain() {
        // Utility / entry-point class
    }

    public static void main(String[] args) {

        // Έλεγχος πλήθους ορισμάτων.
        if (args.length != 1) {
            System.err.println(
                    "Σφάλμα: Απαιτείται ένας όροφος εγκατάστασης.");

            System.err.println(
                    "Χρήση: java user.UserInterfaceMain "
                    + "<όροφος_εγκατάστασης>");

            System.exit(1);
            return;
        }

        int installationFloor;

        // Έλεγχος εγκυρότητας ακέραιου αριθμού.
        try {
            installationFloor = Integer.parseInt(args[0]);

        } catch (NumberFormatException e) {

            System.err.println(
                    "Σφάλμα: Ο όροφος εγκατάστασης "
                    + "πρέπει να είναι έγκυρος ακέραιος αριθμός.");

            System.exit(1);
            return;
        }

        // Έλεγχος αρνητικού ορόφου.
        if (installationFloor < 0) {

            System.err.println(
                    "Σφάλμα: Ο όροφος εγκατάστασης "
                    + "δεν μπορεί να είναι αρνητικός.");

            System.exit(1);
            return;
        }

        CentralClient client = new CentralClient();

        final int totalFloors;

        // Ανάκτηση της διαμόρφωσης του κτιρίου.
        try {
            totalFloors = client.getTotalFloors();

        } catch (IOException e) {

            System.err.println(
                    "Σφάλμα: Αδυναμία ανάκτησης της διαμόρφωσης "
                    + "από το κεντρικό σύστημα.");

            System.err.println(e.getMessage());

            System.exit(1);
            return;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println(
                    "Η επικοινωνία με το κεντρικό σύστημα διακόπηκε.");

            System.exit(1);
            return;
        }

        // Έλεγχος εγκυρότητας πλήθους ορόφων.
        if (totalFloors <= 0) {

            System.err.println(
                    "Σφάλμα: Ο συνολικός αριθμός ορόφων "
                    + "πρέπει να είναι θετικός.");

            System.exit(1);
            return;
        }

        // Έλεγχος αν ο όροφος υπάρχει στο κτίριο.
        if (installationFloor >= totalFloors) {

            System.err.println(
                    "Σφάλμα: Ο όροφος εγκατάστασης πρέπει "
                    + "να είναι μεταξύ 0 και "
                    + (totalFloors - 1) + ".");

            System.exit(1);
            return;
        }

        // Επιτυχής εκκίνηση του τερματικού.
        System.out.println(
                "ΤΕΡΜΑΤΙΚΟ ΧΡΗΣΤΗ - ΟΡΟΦΟΣ: "
                + installationFloor);

        System.out.println(
                "Συνολικός αριθμός ορόφων: "
                + totalFloors);

        // Εκκίνηση της διεπαφής χρήστη.
        InputHandler.startListening(
                installationFloor, totalFloors);
    }
}