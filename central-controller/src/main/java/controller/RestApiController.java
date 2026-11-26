package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import exceptions.InvalidFloorException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/**
 * Υλοποιεί το REST API του Central Controller για την επικοινωνία
 * με εξωτερικούς clients (π.χ. πίνακες κλήσης ορόφων ή monitoring dashboard).
 */
public class RestApiController {
//Εκκινεί τον ενσωματωμένο HTTP Server στη θύρα 8080 και ορίζει τα διαθέσιμα endpoints.
    public static void startServer(CentralService centralService, ElevatorTracker tracker) {
        try {
            // Δημιουργία HTTP server στη θύρα 8080
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

            // 1. Endpoint: POST /api/v1/dispatch (Αίτημα κλήσης ανελκυστήρα από χρήστη)
            server.createContext("/api/v1/dispatch", exchange -> {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1); // Method Not Allowed
                    exchange.close();
                    return;
                }

                // Διάβασμα του request body (JSON)
               StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                 }
            } 

                // Εξαγωγή sourceFloor και destinationFloor από το JSON
                Integer sourceFloor = extractJsonInt(body.toString(), "sourceFloor");
                Integer destinationFloor = extractJsonInt(body.toString(), "destinationFloor");

                // Έλεγχος αν οι όροφοι είναι έγκυροι
                if (sourceFloor == null || destinationFloor == null ||
                        !centralService.isValidFloor(sourceFloor) || !centralService.isValidFloor(destinationFloor)) {
                    sendResponse(exchange, 400, "{\"error\": \"Invalid or out of range floors\"}");
                    return;
                }
                if (sourceFloor.equals(destinationFloor)) {
                    sendResponse(exchange, 400, "{\"error\": \"Source and destination floors cannot be the same\"}");
                     return;
                }
               try {
                    String assignedElevatorId = centralService.assignElevator(sourceFloor, destinationFloor);
                    String jsonResponse = String.format(
                            "{\"assignedElevator\": \"%s\", \"estimatedArrivalSeconds\": 10}",
                            assignedElevatorId
                    );
                    sendResponse(exchange, 200, jsonResponse);
                } catch (InvalidFloorException ex) {
                    sendResponse(exchange, 400, "{\"error\": \"" + ex.getMessage() + "\"}");
                }
                 catch (Exception ex) {
                    sendResponse(exchange, 500, "{\"error\": \"" + ex.getMessage() + "\"}");
                }
            });
            // 2. Endpoint: GET /api/v1/system/overview (Γενική εικόνα συστήματος)
            server.createContext("/api/v1/system/overview", exchange -> {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    exchange.close();
                    return;
                }

                // Επιστροφή κατάστασης από το tracker
                String overviewJson = String.format(
                        "{\"status\": \"All systems operational\", \"totalElevators\": %d}",
                        tracker.getAllElevators().size()
                );
                sendResponse(exchange, 200, overviewJson);
            });
            // 3. Endpoint: POST /api/v1/elevators/{id}/floor (Δυναμική ενημέρωση θέσης από τους ανελκυστήρες)
            server.createContext("/api/v1/elevators/", exchange -> {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    exchange.close();
                    return;
                }

                String path = exchange.getRequestURI().getPath(); // π.χ. /api/v1/elevators/A/floor
                String[] parts = path.split("/");
                if (parts.length != 6 || !"floor".equals(parts[5])) {
                    sendResponse(exchange, 404, "{\"error\": \"Invalid elevator update path\"}");
                    return;
                }

                String elevatorId = parts[4].toUpperCase();
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        body.append(line);
                    }
                }

                Integer newFloor = extractJsonInt(body.toString(), "floor");
                if (newFloor == null) {
                    sendResponse(exchange, 400, "{\"error\": \"Missing floor field\"}");
                    return;
                }

                try {
                    boolean updated = tracker.updateFloor(elevatorId, newFloor);
                    if (updated) {
                        System.out.println("[Central] Ενημέρωση θέσης: Ανελκυστήρας " + elevatorId + " -> Όροφος " + newFloor);
                        sendResponse(exchange, 200, "{\"status\": \"updated\", \"id\": \"" + elevatorId + "\", \"floor\": " + newFloor + "}");
                    } else {
                        sendResponse(exchange, 404, "{\"error\": \"Elevator not found: " + elevatorId + "\"}");
                    }
                } catch (IllegalArgumentException ex) {
                    sendResponse(exchange, 400, "{\"error\": \"" + ex.getMessage() + "\"}");
                }
            });
            
            server.setExecutor(null);
            server.start();
            System.out.println("Ο server του Central Controller ξεκίνησε επιτυχώς στη θύρα 8080...");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Βοηθητική μέθοδος για την αποστολή HTTP απαντήσεων σε μορφή JSON
    private static void sendResponse(HttpExchange exchange, int statusCode, String responseJson) throws IOException {
        byte[] bytes = responseJson.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Βοηθητική μέθοδος για την ανάγνωση ακεραίων τιμών από το JSON κείμενο
    private static Integer extractJsonInt(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }
}
