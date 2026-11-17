package client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CentralClient {

    private static final String SERVER_URL = "http://localhost:8080/api/requests";

    /**
     * Στέλνει το αίτημα ανελκυστήρα στον Κεντρικό Ελεγκτή μέσω REST API (POST).
     */
    public String sendRequest(int installationFloor, int destinationFloor) {
        try {
            // Δημιουργία του JSON payload
            String jsonPayload = String.format("{\"sourceFloor\":%d,\"destinationFloor\":%d}", 
                                               installationFloor, destinationFloor);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            } else {
                return "Σφάλμα διακομιστή: " + response.statusCode();
            }
        } catch (Exception e) {
            return "Αποτυχία σύνδεσης: " + e.getMessage();
        }
    }
}