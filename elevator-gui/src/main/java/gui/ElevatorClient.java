package gui;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
/**
 * HTTP Client για την επικοινωνία του GUI με τον Central Controller (θύρα 8080).
 */
public class ElevatorClient {
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);
    
    private final String baseUrl;
    private final HttpClient httpClient;
    
    public ElevatorClient(String baseUrl) {
        Objects.requireNonNull(baseUrl, "baseUrl must not be null");
        String normalized = baseUrl.trim().replaceAll("/+$", "");
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("baseUrl must not be blank");
        }
        this.baseUrl = normalized;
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
                .header("Accept", "application/json")
                .timeout(REQUEST_TIMEOUT)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return formatResponse(response);
    }

    /**
     * Ανακτά τη γενική κατάσταση του συστήματος από το GET /api/v1/system/overview.
     */
    public String getSystemOverview() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/system/overview"))
                .header("Accept", "application/json")
                .timeout(REQUEST_TIMEOUT)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );
        return formatResponse(response);
    }
    private String formatResponse(HttpResponse<String> response) {
        return "HTTP " + response.statusCode() + " -> " + response.body();
    }
}
