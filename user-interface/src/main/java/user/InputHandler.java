package user;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Διαχειρίζεται την είσοδο από την κονσόλα για την
 * επιλογή ορόφου και συντονίζει τα αιτήματα μετακίνησης
 * με τις {@link CentralClient} και {@link DisplayHandler}.
 */
public class InputHandler {

    private final Scanner scanner;

    public InputHandler() {
        this(new Scanner(System.in));
    }

    /**
     * Constructor για dependency injection (π.χ. σε unit tests).
     *
     * @param scanner ο Scanner από τον οποίο διαβάζεται η είσοδος
     * @throws IllegalArgumentException αν ο scanner είναι null
     */
    public InputHandler(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Ο Scanner δεν μπορεί να είναι null.");
        }
        this.scanner = scanner;
    }

    /**
     * Ζητά συνεχώς όροφο προορισμού από τον χρήστη
     * και αποστέλλει έγκυρα αιτήματα στο κεντρικό σύστημα.
     *
     * @param installationFloor ο όροφος εγκατάστασης του τερματικού
     * @param totalFloors       το συνολικό πλήθος ορόφων του κτιρίου
     */
    public static void startListening(int installationFloor, int totalFloors) {
        startListening(installationFloor, totalFloors, new InputHandler(), new CentralClient());
    }

    /**
     * Υπερφορτωμένη μέθοδος με dependency injection για ευκολότερο έλεγχο
     * (testing).
     *
     * @param installationFloor ο όροφος εγκατάστασης του τερματικού
     * @param totalFloors       το συνολικό πλήθος ορόφων του κτιρίου
     * @param inputHandler      ο διαχειριστής εισόδου
     * @param client            ο client επικοινωνίας με το κεντρικό σύστημα
     */

    public static void startListening(
            int installationFloor,
            int totalFloors,
            InputHandler inputHandler,
            CentralClient client) {

        if (totalFloors <= 0) {
            throw new IllegalArgumentException("Ο συνολικός αριθμός ορόφων πρέπει να είναι θετικός.");
        }
        if (installationFloor < 0 || installationFloor >= totalFloors) {
            throw new IllegalArgumentException(
                    "Ο όροφος εγκατάστασης πρέπει να είναι μεταξύ 0 και " + (totalFloors - 1) + ".");
        }
        if (inputHandler == null) {
            throw new IllegalArgumentException("Ο InputHandler δεν μπορεί να είναι null.");
        }
        if (client == null) {
            throw new IllegalArgumentException("Ο CentralClient δεν μπορεί να είναι null.");
        }

        while (true) {

            int destinationFloor;

            try {
                destinationFloor = inputHandler.getDestinationFloor(totalFloors);

            } catch (NoSuchElementException endOfInput) {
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
     * @throws IllegalArgumentException αν το totalFloors δεν είναι θετικός αριθμός
     * @throws NoSuchElementException   αν εξαντληθεί η είσοδος (EOF)
     */
    public int getDestinationFloor(int totalFloors) {
        if (totalFloors <= 0) {
            throw new IllegalArgumentException("Ο συνολικός αριθμός ορόφων πρέπει να είναι θετικός.");
        }
        int lastFloor = totalFloors - 1;

        while (true) {

            System.out.print(
                    "Εισάγετε τον όροφο προορισμού σας (0 έως "
                            + lastFloor + "): ");

            // Έλεγχος ακέραιας εισόδου.
            if (!scanner.hasNextInt()) {

                if (!scanner.hasNext()) {
                    throw new NoSuchElementException();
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
