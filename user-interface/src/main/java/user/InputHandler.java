package user;
import java.util.Scanner;

public class InputHandler {
    private final Scanner scanner;

    public InputHandler() {
        this.scanner = new Scanner(System.in);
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
