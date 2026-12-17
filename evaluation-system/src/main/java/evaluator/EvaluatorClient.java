package evaluator;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.regex.Pattern;

public class EvaluatorClient {

        private static final Pattern ELEVATOR_ID_PATTERN = Pattern.compile("[A-Za-z]");

        private final HttpClient httpClient;
        private final URI centralUri;

        /**
         * Creates an EvaluatorClient connected to the central controller.
         *
         * @param centralHost central controller host
         * @param centralPort central controller port
         * @throws IllegalArgumentException if host or port are invalid
         */
        public EvaluatorClient(String centralHost, int centralPort) {
                this.centralUri = createBaseUri(centralHost, centralPort);
                this.httpClient = HttpClient.newBuilder()
                                .connectTimeout(Duration.ofSeconds(5))
                                .build();
        }

        /**
         * Sends a dispatch request to the central controller.
         *
         * @param sourceFloor      pickup floor
         * @param destinationFloor destination floor
         * @return HTTP response
         * @throws IOException              if communication fails
         * @throws InterruptedException     if the operation is interrupted
         * @throws IllegalArgumentException if floor values are invalid
         */
        public HttpResponse<String> sendDispatchRequest(
                        int sourceFloor, int destinationFloor)
                        throws IOException, InterruptedException {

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

        /**
         * Retrieves the current status of an elevator.
         *
         * @param host         elevator controller host
         * @param elevatorPort elevator controller port
         * @param elevatorId   elevator identifier
         * @return HTTP response containing elevator status
         * @throws IOException              if communication fails
         * @throws InterruptedException     if the operation is interrupted
         * @throws IllegalArgumentException if parameters are invalid
         */
        public HttpResponse<String> getElevatorStatus(
                        String host, int elevatorPort, String elevatorId)
                        throws IOException, InterruptedException {

                if (elevatorId == null || !ELEVATOR_ID_PATTERN.matcher(elevatorId).matches()) {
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

        /**
         * Retrieves a system overview from the central controller.
         *
         * @return HTTP response containing system overview data
         * @throws IOException          if communication fails
         * @throws InterruptedException if the operation is interrupted
         */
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

        /**
         * Creates and validates a base URI.
         *
         * @param host server host
         * @param port server port
         * @return validated URI
         * @throws IllegalArgumentException if host or port are invalid
         */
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
