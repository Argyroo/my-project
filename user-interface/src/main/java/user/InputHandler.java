package user;

import java.util.Scanner;

/**
 * Διαχειρίζεται την είσοδο από την κονσόλα για την επιλογή ορόφου και
 * συντονίζει
 * τα αιτήματα μετακίνησης με τις {@link CentralClient} και
 * {@link DisplayHandler}.
 */
public class InputHandler {
    private final Scanner scanner;

    public InputHandler() {
        this.scanner = new Scanner(System.in);
        /**
         * Ζητά συνεχώς όροφο προορισμού από τον χρήστη και αποστέλλει έγκυρα αιτήματα
         * στην {@link CentralClient}, εμφανίζοντας την απάντηση μέσω της
         * {@link DisplayHandler}.
         *
         * @param installationFloor ο όροφος στον οποίο είναι εγκατεστημένο το τερματικό
         *                          εισόδου
         */
    }

    public static void startListening(int installationFloor) {
        InputHandler inputHandler = new InputHandler();
        CentralClient client = new CentralClient();
        int maxFloors = 10;

        while (true) {
            int destinationFloor = inputHandler.getDestinationFloor(maxFloors);
            if (destinationFloor == installationFloor) {
                System.out.println("Βρίσκεστε ήδη στον όροφο " + installationFloor + ".");
                continue;
            }
            String response = client.sendRequest(installationFloor, destinationFloor);
            DisplayHandler.showResponse(response);
        }
    }

    /**
     * Ζητά από τον χρήστη να εισάγει έναν έγκυρο ακέραιο όροφο στο διάστημα
     * {@code [0, maxFloors]}. Τυχόν μη ακέραιες τιμές απορρίπτονται από το
     * {@link Scanner}.
     *
     * @param maxFloors το ανώτατο επιτρεπτό όριο ορόφου (με κατώτατο όριο το
     *                  {@code 0})
     * @return τον ελεγμένο όροφο προορισμού από {@code 0} έως {@code maxFloors}
     *         (συμπεριλαμβανομένων)
     */
    public int getDestinationFloor(int maxFloors) {
        int destination = -1;
        while (true) {
            System.out.print("Εισάγετε τον όροφο προορισμού σας (0 έως " + maxFloors + "): ");
            if (scanner.hasNextInt()) {
                destination = scanner.nextInt();
                if (destination >= 0 && destination <= maxFloors) {
                    break;
                } else {
                    System.out.println("Σφάλμα: Ο όροφος πρέπει να είναι μεταξύ 0 και " + maxFloors + ".");
                }
            } else {
                System.out.println("Μη έγκυρη είσοδος. Παρακαλώ δώστε έναν ακέραιο αριθμό.");
                scanner.next(); // Καθαρισμός του buffer
            }
        }
        return destination;
    }
}
