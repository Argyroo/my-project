package userinterface;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class Main {
    /**
     * Το σημείο εισόδου (entry point) της εφαρμογής τερματικού χρήστη (CLI UI).
     * Διαβάζει τον όροφο εγκατάστασης από τα ορίσματα εκτέλεσης (args) και 
     * ζητάει από τον χρήστη τον όροφο προορισμού μέσω κονσόλας.
     *
     * @param args Τα ορίσματα γραμμής εντολών. Αναμένεται τουλάχιστον ο όροφος εγκατάστασης.
     */
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Σφάλμα! Χρήση: java client.Main <όροφος_εγκατάστασης>");
            return;
        }

        int installationFloor = Integer.parseInt(args[0]);
        System.out.println("ΤΕΡΜΑΤΙΚΟ ΧΡΗΣΤΗ - ΟΡΟΦΟΣ: " + installationFloor);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Εισάγετε τον όροφο προορισμού σας: ");
        int destinationFloor = scanner.nextInt();

        try {
            String jsonPayload = String.format("{\"sourceFloor\":%d,\"destinationFloor\":%d}", 
                                               installationFloor, destinationFloor);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/requests"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                System.out.println(">>> " + response.body() + " <<<");
            } else {
                System.out.println("Σφάλμα διακομιστή: " + response.statusCode());
            }
        } catch (Exception e) {
            System.out.println("Αποτυχία σύνδεσης: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}
