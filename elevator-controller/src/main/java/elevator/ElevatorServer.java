package elevator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * HTTP server that exposes endpoints for dispatching elevator destinations
 * and querying current elevator status.
 */
public class ElevatorServer {
    private final int port;
    private final ElevatorActions elevator;
    private HttpServer server;

    public ElevatorServer(int port, ElevatorActions elevator) {
        this.port = port;
        this.elevator = elevator;
    }

    /**
     * Starts the HTTP server and registers the destination and status endpoints.
     *
     * @throws IOException if the server socket cannot be created or bound
     */
    public void start() throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        String basePath = "/api/v1/elevators/" + elevator.getId();

        // 1. POST /api/v1/elevators/{id}/destinations
        server.createContext(basePath + "/destinations", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            String body = readBody(exchange);

            // Ανάκτηση των στοιχείων πλήρους διαδρομής.
            Integer pickupFloor =
                    extractJsonInt(body, "pickupFloor");

            Integer destinationFloor =
                    extractJsonInt(body, "destinationFloor");

            // Έλεγχος αν το αίτημα αφορά πλήρη διαδρομή.
            if (pickupFloor != null || destinationFloor != null) {

                // Απαιτούνται και οι δύο όροφοι.
                // Δεν επιτρέπεται ταυτόχρονα μεμονωμένη στάση.
                if (pickupFloor == null
                        || destinationFloor == null
                        || extractJsonInt(body, "stopFloor") != null) {

                    sendJson(exchange, 400,
                            "{\"error\":\"Expected pickupFloor "
                            + "and destinationFloor only\"}");

                    return;
                }

                try {

                    // Προσθήκη παραλαβής και προορισμού
                    // με τη σωστή σειρά.
                    int wait = elevator.queueTripAndEstimate(pickupFloor, destinationFloor);
                    exchange.getResponseHeaders().set("X-Estimated-Wait-Seconds", Integer.toString(wait));

                    System.out.println(
                            "[Elevator " + elevator.getId()
                            + "] Queued trip: "
                            + pickupFloor
                            + " -> "
                            + destinationFloor);

                } catch (IllegalArgumentException e) {

                    sendJson(exchange, 400,
                            "{\"error\":\"Invalid trip\"}");

                    return;
                }

                // Επιτυχής καταχώριση της διαδρομής.
                sendJson(exchange, 200,
                        "{\"status\":\"queued\"}");

                return;
            }

            // Διατήρηση συμβατότητας με μεμονωμένες στάσεις.
            Integer stopFloor = extractJsonInt(body, "stopFloor");

            if (stopFloor == null) {
                sendJson(exchange, 400, "{\"error\": \"Missing stopFloor\"}");
                return;
            }

            try {
                elevator.moveToFloor(stopFloor);
                System.out.println("[Elevator " + elevator.getId()
                        + "] Queued stop at floor: " + stopFloor);
                sendJson(exchange, 200,
                        "{\"status\": \"queued\", \"stopFloor\": " + stopFloor + "}");
            } catch (IllegalArgumentException e) {
                sendJson(exchange, 400,
                        "{\"error\": \"" + e.getMessage() + "\"}");
            }
        });

        // 2. GET /api/v1/elevators/{id}/status
        server.createContext(basePath + "/estimate", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }
            String query = exchange.getRequestURI().getQuery();
            if (query == null || !query.matches("pickup=[0-9]{1,3}")) {
                sendJson(exchange, 400, "{}");
                return;
            }
            if (elevator.getOperationalStatus() != ElevatorActions.OperationalStatus.OK) {
                sendJson(exchange, 503, "{}");
                return;
            }
            try {
                int seconds = elevator.estimatePickup(Integer.parseInt(query.substring(7)));
                sendJson(exchange, 200, Integer.toString(seconds));
            } catch (IllegalArgumentException invalid) {
                sendJson(exchange, 400, "{}");
            }
        });

        server.createContext(basePath + "/status", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            String json = String.format(
                    "{\"id\": \"%s\", \"currentFloor\": %d, \"direction\": \"%s\", \"status\": \"%s\", \"doors\": \"%s\"}",
                    elevator.getId(),
                    elevator.getCurrentfloor(),
                    elevator.getDirection().name(),
                    elevator.getStatus().name(),
                    elevator.getDoorState());

            sendJson(exchange, 200, json);
        });

        server.setExecutor(null);
        server.start();

        System.out.println("ElevatorServer [" + elevator.getId()
                + "] started on port " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("ElevatorServer stopped");
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        StringBuilder body = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(exchange.getRequestBody(),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }

        return body.toString();
    }

    private void sendJson(HttpExchange exchange,
                          int statusCode,
                          String responseJson) throws IOException {

        byte[] bytes = responseJson.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private Integer extractJsonInt(String json, String key) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)");

        Matcher matcher = pattern.matcher(json);

        return matcher.find()
                ? Integer.parseInt(matcher.group(1))
                : null;
    }
} 