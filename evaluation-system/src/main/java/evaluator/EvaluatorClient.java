package evaluator;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;

public class EvaluatorClient {
    private final HttpClient httpClient;
    private final URI centralUri;

    // Αρχικοποίηση του client με τη διεύθυνση και την πόρτα του Κεντρικού Συστήματος
    public EvaluatorClient(String centralHost, int centralPort) {
        this.centralUri = createBaseUri(centralHost, centralPort);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    // Στέλνει εικονικό αίτημα επιβάτη στο Κεντρικό Σύστημα
    public HttpResponse<String> sendDispatchRequest(
            int sourceFloor, int destinationFloor)
            throws IOException, InterruptedException {
        // Ο server επικυρώνει τους ορόφους· παραμένει δυνατή η δοκιμή μη έγκυρων τιμών.
        if (sourceFloor < 0) {
            throw new IllegalArgumentException("sourceFloor must not be negative");
        }
        if (destinationFloor < 0) {
            throw new IllegalArgumentException("destinationFloor must not be negative");
        }

        String jsonBody = String.format(Locale.ROOT,
                "{\"sourceFloor\":%d,\"destinationFloor\":%d}",
                sourceFloor, destinationFloor);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(centralUri.resolve("/api/v1/dispatch"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        return httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());
    }

    // Ζητάει την κατάσταση ενός συγκεκριμένου ανελκυστήρα (A-Z)
    public HttpResponse<String> getElevatorStatus(
            String host, int elevatorPort, String elevatorId)
            throws IOException, InterruptedException {
        // Έλεγχος αν το ID του ανελκυστήρα είναι έγκυρο γράμμα (A έως Z)
        if (elevatorId == null || !elevatorId.matches("[A-Za-z]")) {
            throw new IllegalArgumentException(
                    "Elevator ID must be a letter from A to Z.");
        }
        String id = elevatorId.toUpperCase(Locale.ROOT);
        URI baseUri = createBaseUri(host, elevatorPort);
        URI statusUri = baseUri.resolve(
                "/api/v1/elevators/" + id + "/status");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(statusUri)
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();
        return httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());
    }

    // Ζητάει τη συνολική εικόνα/κατάσταση (overview) από το Κεντρικό Σύστημα
    public HttpResponse<String> getSystemOverview()
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(centralUri.resolve("/api/v1/system/overview"))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();
        return httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());
    }

    // Βοηθητική μέθοδος για έλεγχο εγκυρότητας και δημιουργία του βασικού URI
    private static URI createBaseUri(String host, int port) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Host must not be blank.");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException(
                    "Port must be between 1 and 65535.");
        }
        try {
            URI uri = new URI("http", null, host, port, "/", null, null);
            return uri.parseServerAuthority();
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException(
                    "Invalid server address.", exception);
        }
    }
}
