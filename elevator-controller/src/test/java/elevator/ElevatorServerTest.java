package elevator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ElevatorServerTest {
    private ElevatorServer server;
    private ElevatorActions elevator;
    private HttpClient client;
    private final int testPort = 8085;

    @Before
    public void setUp() throws Exception {
        elevator = new ElevatorActions("A", 0, 0, 10);
        server = new ElevatorServer(testPort, elevator);
        server.start();
        client = HttpClient.newHttpClient();
    }

    @After
    public void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    public void testGetElevator() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + testPort + "/api/v1/elevators/A/status"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("floor") || response.body().contains("currentFloor"));
    }

    @Test
    public void testPostElevator() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + testPort + "/api/v1/elevators/A/destinations"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"stopFloor\": 5}"))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals(5, elevator.getNextStops().get(0).intValue());
    }

    @Test
    public void testDeleteNotAllowed() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + testPort + "/api/v1/elevators/A/status"))
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(405, response.statusCode());
    }
    /**
 * Ελέγχει ότι η παραλαβή καταχωρίζεται πριν
 * από τον προορισμό του επιβάτη.
 */
@Test
public void queuesPickupBeforeDropoff() throws Exception {

    // Δημιουργία αιτήματος πλήρους διαδρομής.
    String jsonPayload =
            "{\"pickupFloor\":8,\"destinationFloor\":2}";

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(
                    "http://localhost:" + testPort
                    + "/api/v1/elevators/A/destinations"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build();

    // Αποστολή αιτήματος.
    HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString());

    // Έλεγχος επιτυχούς απόκρισης.
    assertEquals(200, response.statusCode());

    // Έλεγχος σωστής σειράς στάσεων.
    assertEquals(
            java.util.List.of(8, 2),
            elevator.getActiveRoute());
}
}
