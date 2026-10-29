import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class EvaluatorClient {
    private final HttpClient httpClient;
    private final String centralUrl;

    public EvaluatorClient(String centralHost, int centralPort) {
        this.centralUrl = "http://" + centralHost + ":" + centralPort;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    // Στέλνει εικονικό αίτημα επιβάτη στο Κεντρικό Σύστημα (POST /api/v1/dispatch)
    public HttpResponse<String> sendDispatchRequest(int sourceFloor, int destinationFloor) throws Exception {
        String jsonBody = String.format("{\"sourceFloor\": %d, \"destinationFloor\": %d}", sourceFloor, destinationFloor);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(centralUrl + "/api/v1/dispatch"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Ζητάει την κατάσταση ενός ανελκυστήρα (GET /api/v1/status)
    public HttpResponse<String> getElevatorStatus(String host, int elevatorPort) throws Exception {
        String url = "http://" + host + ":" + elevatorPort + "/api/v1/status";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
