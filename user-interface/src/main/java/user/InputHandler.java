package user;

import java.util.Scanner;

/**
 * Διαχειρίζεται την είσοδο από την κονσόλα για την
 * επιλογή ορόφου και συντονίζει τα αιτήματα μετακίνησης
 * με τις {@link CentralClient} και {@link DisplayHandler}.
 */
public class InputHandler {

    private final Scanner scanner;

    public InputHandler() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Ζητά συνεχώς όροφο προορισμού από τον χρήστη
     * και αποστέλλει έγκυρα αιτήματα στο κεντρικό σύστημα.
     *
     * @param installationFloor ο όροφος εγκατάστασης του τερματικού
     * @param totalFloors το συνολικό πλήθος ορόφων του κτιρίου
     */
    public static void startListening(
            int installationFloor, int totalFloors) {

        InputHandler inputHandler = new InputHandler();
        CentralClient client = new CentralClient();

        while (true) {

            int destinationFloor;

            try {
                destinationFloor =
                        inputHandler.getDestinationFloor(totalFloors);

            } catch (java.util.NoSuchElementException endOfInput) {
                return;
            }

            // Έλεγχος ίδιου ορόφου.
            if (destinationFloor == installationFloor) {

                System.out.println(
                        "Βρίσκεστε ήδη στον όροφο "
                        + installationFloor + ".");

                continue;
            }

            // Αποστολή αιτήματος στο κεντρικό σύστημα.
            String response = client.sendRequest(
                    installationFloor, destinationFloor);

            // Εμφάνιση της απάντησης.
            DisplayHandler.showResponse(response);
        }
    }

    /**
     * Ζητά έγκυρο όροφο προορισμού από τον χρήστη.
     *
     * @param totalFloors το συνολικό πλήθος ορόφων
     * @return έγκυρος όροφος από 0 έως totalFloors - 1
     */
    public int getDestinationFloor(int totalFloors) {

        int lastFloor = totalFloors - 1;

        while (true) {

            System.out.print(
                    "Εισάγετε τον όροφο προορισμού σας (0 έως "
                    + lastFloor + "): ");

            // Έλεγχος ακέραιας εισόδου.
            if (!scanner.hasNextInt()) {

                if (!scanner.hasNext()) {
                    throw new java.util.NoSuchElementException();
                }

                scanner.next();

                System.out.println(
                        "Παρακαλώ δώστε έναν ακέραιο αριθμό.");

                continue;
            }

            int destination = scanner.nextInt();

            // Έλεγχος επιτρεπτών ορίων.
            if (destination >= 0 && destination < totalFloors) {
                return destination;
            }

            System.out.println(
                    "Σφάλμα: Επιλέξτε όροφο από 0 έως "
                    + lastFloor + ".");
        }
    }
} 
