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
    private HttpServer server; // <-- 1. Make this a class field

    public ElevatorServer(int port, ElevatorActions elevator) {
        this.port = port;
        this.elevator = elevator;
    }

    public void start() throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0); // <-- 2. Assign to the field
        
        // Ορισμός του endpoint /elevator
        server.createContext("/elevator", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String method = exchange.getRequestMethod();

                if ("GET".equals(method)) {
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
                    InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                    BufferedReader reader = new BufferedReader(isr);
                    StringBuilder body = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        body.append(line);
                    }
                    
                    int targetFloor = Integer.parseInt(body.toString().replaceAll("[^0-9]", ""));
                    elevator.moveToFloor(targetFloor);

                    String response = "{\"status\": \"success\", \"target\": " + targetFloor + "}";
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.close();
                    
                } else {
                    exchange.sendResponseHeaders(405, -1);
                }
            }
        });

        server.setExecutor(null); 
        server.start();
        System.out.println("ElevatorServer started on port " + port);
    }

    // <-- 3. Add this stop() method
    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("ElevatorServer stopped");
        }
    }
}
