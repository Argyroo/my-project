package evaluator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EvaluatorClientTest {

    private EvaluatorClient client;

    @BeforeEach
    void setUp() {
        // Arxikopoiisi tou client prin apo kathe test me egkyra stoixia
        client = new EvaluatorClient("localhost", 8080);
    }

    @Test
    void testClientInitializationSuccess() {
        assertNotNull(client, "O EvaluatorClient prepei na arxikopoiitai epituxws.");
    }

    @Test
    void testInvalidHostThrowsException() {
        // Elegxos oti keno, null i blank host petaei IllegalArgumentException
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
        // Elegxos oti mi egkyres portes (ektos orion 1-65535) petoun eksairesi
        assertThrows(IllegalArgumentException.class, () -> {
            new EvaluatorClient("localhost", 0);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new EvaluatorClient("localhost", 70000);
        });
    }

    @Test
    void testGetElevatorStatusInvalidIdThrowsException() {
        // Elegxos oti an to elevatorId den einai mono ena gramma (A-Z), petaei IllegalArgumentException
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
            client.sendDispatchRequest(-1,5);
        });
    }

    @Test
    void testNegativeDestinationFloorThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.sendDispatchRequest(1,-5);
        });
    }
}
