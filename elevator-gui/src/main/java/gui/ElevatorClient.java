
package gui;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/**
 * HTTP Client για την επικοινωνία του GUI
 * με τον Central Controller (θύρα 8080).
 */
public class ElevatorClient {

    /** Μέγιστος χρόνος αναμονής για τη σύνδεση. */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);

    /** Μέγιστος χρόνος αναμονής για την απόκριση. */
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);

    /** Βασική διεύθυνση του Κεντρικού Ελεγκτή. */
    private final String baseUrl;

    /** Πελάτης HTTP για την αποστολή αιτημάτων. */
    private final HttpClient httpClient;

    /**
     * Δημιουργεί έναν πελάτη HTTP.
     *
     * @param serverUrl η βασική διεύθυνση του Κεντρικού Ελεγκτή
     */
    public ElevatorClient(final String serverUrl) {
        Objects.requireNonNull(serverUrl, "baseUrl must not be null");

        String normalized = serverUrl.trim().replaceAll("/+$", "");

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("baseUrl must not be blank");
        }

        this.baseUrl = normalized;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
    }

    /**
     * Στέλνει αίτημα κλήσης ανελκυστήρα στο POST /api/v1/dispatch.
     *
     * @param sourceFloor ο όροφος εκκίνησης
     * @param destinationFloor ο όροφος προορισμού
     * @return η μορφοποιημένη απόκριση του διακομιστή
     * @throws Exception αν αποτύχει η αποστολή του αιτήματος
     */
    public String requestElevator(final int sourceFloor,
            final int destinationFloor) throws Exception {

        String jsonBody = String.format(
                "{\"sourceFloor\": %d, \"destinationFloor\": %d}",
                sourceFloor, destinationFloor
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/dispatch"))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .timeout(REQUEST_TIMEOUT)
                .POST(HttpRequest.BodyPublishers.ofString(
                        jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        return formatResponse(response);
    }

    /**
     * Ανακτά τη γενική κατάσταση του συστήματος
     * από το GET /api/v1/system/overview.
     *
     * @return η μορφοποιημένη απόκριση του διακομιστή
     * @throws Exception αν αποτύχει η αποστολή του αιτήματος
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

    /**
     * Μορφοποιεί την απόκριση HTTP.
     *
     * @param response η απόκριση του διακομιστή
     * @return ο κωδικός κατάστασης και το σώμα της απόκρισης
     */
    private String formatResponse(final HttpResponse<String> response) {
        return "HTTP " + response.statusCode() + " -> " + response.body();
    }
}
