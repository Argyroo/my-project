package gui;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElevatorClientTest {

    private HttpServer server;
    private ElevatorClient client;

    private int responseCode;
    private String responseBody;

    private String receivedMethod;
    private String receivedBody;
    private String receivedContentType;

    @Before
    public void setUp() throws IOException {
        server = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0);

        responseCode = 200;
        responseBody = "{}";

        server.createContext("/api/v1/dispatch", exchange -> {
            receivedMethod = exchange.getRequestMethod();

            receivedContentType = exchange.getRequestHeaders()
                    .getFirst("Content-Type");

            receivedBody = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8);

            sendResponse(exchange);
        });

        server.createContext("/api/v1/system/overview", exchange -> {
            receivedMethod = exchange.getRequestMethod();
            sendResponse(exchange);
        });

        server.start();

        int port = server.getAddress().getPort();

        client = new ElevatorClient("http://localhost:" + port);
    }

    @After
    public void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void sendResponse(HttpExchange exchange)
            throws IOException {

        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json");

        exchange.sendResponseHeaders(responseCode, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        } finally {
            exchange.close();
        }
    }

    @Test
    public void testSuccessfulElevatorRequest() throws Exception {
        responseBody = "{\"assignedElevator\":\"A\","
                + "\"estimatedWaitSeconds\":10}";

        String response = client.requestElevator(0, 5);

        assertEquals("HTTP 200 -> " + responseBody, response);
    }

    @Test
    public void testDispatchRequestMethod() throws Exception {
        client.requestElevator(0, 5);

        assertEquals("POST", receivedMethod);
    }

    @Test
    public void testDispatchRequestBody() throws Exception {
        client.requestElevator(2, 8);

        assertEquals(
                "{\"sourceFloor\":2,\"destinationFloor\":8}",
                receivedBody.replaceAll("\\s+", ""));
    }

    @Test
    public void testContentType() throws Exception {
        client.requestElevator(0, 5);

        assertEquals(
                "application/json; charset=UTF-8",
                receivedContentType);
    }

    @Test
    public void testBadRequestResponse() throws Exception {
        responseCode = 400;
        responseBody = "{\"error\":\"Invalid floor\"}";

        String response = client.requestElevator(0, 0);

        assertEquals("HTTP 400 -> " + responseBody, response);
    }

    @Test
    public void testUnavailableElevators() throws Exception {
        responseCode = 503;
        responseBody = "{\"error\":\"No elevators available\"}";

        String response = client.requestElevator(0, 5);

        assertEquals("HTTP 503 -> " + responseBody, response);
    }

    @Test
    public void testInternalServerError() throws Exception {
        responseCode = 500;
        responseBody = "{\"error\":\"Internal server error\"}";

        String response = client.requestElevator(0, 5);

        assertEquals("HTTP 500 -> " + responseBody, response);
    }

    @Test
    public void testSystemOverview() throws Exception {
        responseBody = "{\"totalElevators\":3}";

        String response = client.getSystemOverview();

        assertEquals("HTTP 200 -> " + responseBody, response);
        assertEquals("GET", receivedMethod);
    }

    @Test(expected = NullPointerException.class)
    public void testNullBaseUrl() {
        new ElevatorClient(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyBaseUrl() {
        new ElevatorClient("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBlankBaseUrl() {
        new ElevatorClient("   ");
    }

    @Test
    public void testBaseUrlNormalization() throws Exception {
        int port = server.getAddress().getPort();

        ElevatorClient normalizedClient = new ElevatorClient(
                " http://localhost:" + port + "/ ");

        String response = normalizedClient.requestElevator(0, 5);

        assertEquals("HTTP 200 -> {}", response);
    }

    @Test(expected = IOException.class)
    public void testServerDisconnection() throws Exception {
        server.stop(0);
        server = null;

        client.requestElevator(0, 5);
    }
}
