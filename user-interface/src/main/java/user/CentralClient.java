<<<<<<< HEAD:user-interface/src/main/java/CentralClient.java
=======
package user;
>>>>>>> 38f6a76503f28c837544054a58ec8fc5aa442390:user-interface/src/main/java/user/CentralClient.java

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CentralClient {
private static final String SERVER_URL = "http://localhost:8080/api/v1/dispatch";
/**
     * Στέλνει ένα αίτημα κλήσης ανελκυστήρα στον Κεντρικό Ελεγκτή μέσω REST API.
     * Δημιουργεί ένα JSON payload με τον όροφο εγκατάστασης και προορισμού 
     * και εκτελεί HTTP POST αίτημα.
     *
     * @param installationFloor Ο όροφος όπου βρίσκεται ο χρήστης (source floor).
     * @param destinationFloor  Ο όροφος στον οποίο επιθυμεί να μεταβεί ο χρήστης (destination floor).
     * @return Το μήνυμα απάντησης από τον διακομιστή (response body) ή μήνυμα σφάλματος σε περίπτωση αποτυχίας.
     */
   
    public String sendRequest(int installationFloor, int destinationFloor) {
        try {
            // Δημιουργία του JSON payload
            String jsonPayload = String.format("{\"sourceFloor\":%d,\"destinationFloor\":%d}", 
                                               installationFloor, destinationFloor);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/v1/dispatch"))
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
