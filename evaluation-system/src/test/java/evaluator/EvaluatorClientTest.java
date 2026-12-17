package evaluator;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EvaluatorClientTest {

    private EvaluatorClient client;

    @BeforeEach
    void setUp() {

        client = new EvaluatorClient("localhost", 8080);
    }

    @Test
    void testClientInitializationSuccess() {
        assertNotNull(client, "EvaluationClient should be initialized successfully.");
    }

    @Test
    void testInvalidHostThrowsException() {

        assertThrows(IllegalArgumentException.class, () -> {
            new EvaluatorClient("", 8080);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new EvaluatorClient(null, 8080);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new EvaluatorClient("   ", 8080);
        });
    }

    @Test
    void testInvalidPortThrowsException() {

        assertThrows(IllegalArgumentException.class, () -> {
            new EvaluatorClient("localhost", 0);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new EvaluatorClient("localhost", 70000);
        });
    }

    @Test
    void testGetElevatorStatusInvalidIdThrowsException() {

        assertThrows(IllegalArgumentException.class, () -> {
            client.getElevatorStatus("localhost", 8080, null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            client.getElevatorStatus("localhost", 8080, "123");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            client.getElevatorStatus("localhost", 8080, "A1");
        });
    }

    @Test
    void testNegativeSourceFloorThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.sendDispatchRequest(-1, 5);
        });
    }

    @Test
    void testNegativeDestinationFloorThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.sendDispatchRequest(1, -5);
        });
    }
}
