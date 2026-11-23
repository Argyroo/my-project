package user;
import java.io.InputStream;
import java.util.Scanner;

public class InputHandler {
    private final Scanner scanner;

    public InputHandler() {
        this.scanner = new Scanner(System.in);
    }

    public int getDestinationFloor(int maxFloors) {
        int destination = -1;
        while (true) {
            System.out.print("Εισάγετε τον όροφο προορισμού σας (0 έως " + maxFloors + "): ");
            if (scanner.hasNextInt()) {
                destination = scanner.nextInt();
                if (destination >= 0 && destination <= maxFloors) {
                    CentralClient.sendRequest(installationFloor, destination);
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
