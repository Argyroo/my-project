package gui;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
/**
 * HTTP Client για την επικοινωνία του GUI με τον Central Controller (θύρα 8080).
 */
public class ElevatorClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    public ElevatorClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }
    /**
     * Στέλνει αίτημα κλήσης ανελκυστήρα στο POST /api/v1/dispatch.
     */
    public String requestElevator(int sourceFloor, int destinationFloor) throws Exception {
        String jsonBody = String.format(
                "{\"sourceFloor\": %d, \"destinationFloor\": %d}",
                sourceFloor, destinationFloor
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/dispatch"))
                .header("Content-Type", "application/json; charset=UTF-8")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return "HTTP " + response.statusCode() + " -> " + response.body();
    }

    /**
     * Ανακτά τη γενική κατάσταση του συστήματος από το GET /api/v1/system/overview.
     */
    public String getSystemOverview() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/system/overview"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return "HTTP " + response.statusCode() + " -> " + response.body();
    }
}