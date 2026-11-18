package elevator;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class ElevatorServer {
    private final int port;
    private final ElevatorActions elevator;

    public ElevatorServer(int port, ElevatorActions elevator) {
        this.port = port;
        this.elevator = elevator;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Ορισμός του endpoint /elevator
        server.createContext("/elevator", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String method = exchange.getRequestMethod();

                if ("GET".equals(method)) {
                    // Επιστροφή της κατάστασης του ασανσέρ σε μορφή JSON
                    String response = String.format(
                    "{\"floor\": %d, \"moving\": %b}",
                    elevator.getCurrentfloor(),
                    elevator.getStatus() == ElevatorActions.Status.MOVING
                    );
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.close();
                    
                } else if ("POST".equals(method)) {
                    // Ανάγνωση της εντολής/προορισμού από το σώμα του αιτήματος (body)
                    InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                    BufferedReader reader = new BufferedReader(isr);
                    StringBuilder body = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        body.append(line);
                    }
                    
                    // Εξαγωγή του ορόφου προορισμού (προσαρμόστε ανάλογα με το πώς στέλνει τα δεδομένα ο controller)
                    int targetFloor = Integer.parseInt(body.toString().replaceAll("[^0-9]", ""));
                    elevator.moveToFloor(targetFloor);

                    String response = "{\"status\": \"success\", \"target\": " + targetFloor + "}";
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.close();
                    
                } else {
                    // Αν είναι άλλη μέθοδος, επιστρέφουμε 405 (Method Not Allowed)
                    exchange.sendResponseHeaders(405, -1);
                }
            }
        });

        server.setExecutor(null); 
        server.start();
        System.out.println("ElevatorServer started on port " + port);
    }
}
