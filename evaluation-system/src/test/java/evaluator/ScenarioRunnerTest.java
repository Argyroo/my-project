package evaluator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScenarioRunnerTest {

    @Mock
    private EvaluatorClient client;

    @Mock
    private MetricsCollector metrics;

    @Mock
    private HttpResponse<String> mockResponse;

    private ScenarioRunner scenarioRunner;

    @BeforeEach
    void setUp() {
        scenarioRunner = new ScenarioRunner(client, metrics);
    }

    @Test
    void testRunScenario_MorningRush_Success() throws Exception {
        // Προετοιμασία mock απόκρισης (HTTP 200)
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"assignedElevator\": \"E1\", \"estimatedArrivalSeconds\": 12}");
        when(client.sendDispatchRequest(anyInt(), anyInt())).thenReturn(mockResponse);

        int numRequests = 5;
        int maxFloors = 10;

        // Εκτέλεση (delayMs = 0 για γρήγορο τεστ)
        scenarioRunner.runScenario("MORNING_RUSH", numRequests, maxFloors, 0);

        // Έλεγχος ορίων ορόφων με ArgumentCaptor
        ArgumentCaptor<Integer> sourceCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> destCaptor = ArgumentCaptor.forClass(Integer.class);

        verify(client, times(numRequests)).sendDispatchRequest(sourceCaptor.capture(), destCaptor.capture());

        List<Integer> sources = sourceCaptor.getAllValues();
        List<Integer> dests = destCaptor.getAllValues();

        for (int i = 0; i < numRequests; i++) {
            assertEquals(0, sources.get(i), "Στο MORNING_RUSH η αφετηρία πρέπει να είναι πάντα 0");
            assertTrue(dests.get(i) >= 1 && dests.get(i) < maxFloors, 
                    "Ο προορισμός πρέπει να είναι μεταξύ 1 και " + (maxFloors - 1));
        }

        // Επιβεβαίωση καταγραφής μετρικών και αναφοράς
        verify(metrics, times(numRequests)).recordSuccess(anyLong(), eq(12));
        verify(metrics, never()).recordFailure();
        verify(metrics, times(1)).printReport("MORNING_RUSH");
    }

    @Test
    void testRunScenario_RandomTraffic_DifferentFloors() throws Exception {
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"assignedElevator\": \"E2\", \"estimatedArrivalSeconds\": 5}");
        when(client.sendDispatchRequest(anyInt(), anyInt())).thenReturn(mockResponse);

        int numRequests = 20;
        int maxFloors = 5;

        scenarioRunner.runScenario("RANDOM_TRAFFIC", numRequests, maxFloors, 0);

        ArgumentCaptor<Integer> sourceCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> destCaptor = ArgumentCaptor.forClass(Integer.class);

        verify(client, times(numRequests)).sendDispatchRequest(sourceCaptor.capture(), destCaptor.capture());

        List<Integer> sources = sourceCaptor.getAllValues();
        List<Integer> dests = destCaptor.getAllValues();

        for (int i = 0; i < numRequests; i++) {
            int src = sources.get(i);
            int dst = dests.get(i);
            assertTrue(src >= 0 && src < maxFloors);
            assertTrue(dst >= 0 && dst < maxFloors);
            assertNotEquals(src, dst, "Η αφετηρία και ο προορισμός δεν πρέπει να ταυτίζονται");
        }

        verify(metrics, times(numRequests)).recordSuccess(anyLong(), eq(5));
        verify(metrics, times(1)).printReport("RANDOM_TRAFFIC");
    }

    @Test
    void testRunScenario_HttpFailure() throws Exception {
        // Προσομοίωση σφάλματος HTTP 500
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockResponse.body()).thenReturn("Internal Server Error");
        when(client.sendDispatchRequest(anyInt(), anyInt())).thenReturn(mockResponse);

        scenarioRunner.runScenario("TEST_FAIL", 3, 5, 0);

        verify(metrics, times(3)).recordFailure();
        verify(metrics, never()).recordSuccess(anyLong(), anyInt());
        verify(metrics, times(1)).printReport("TEST_FAIL");
    }

    @Test
    void testRunScenario_NetworkException() throws Exception {
        // Προσομοίωση σφάλματος σύνδεσης
        when(client.sendDispatchRequest(anyInt(), anyInt()))
                .thenThrow(new RuntimeException("Connection refused"));

        scenarioRunner.runScenario("TEST_EXCEPTION", 2, 5, 0);

        verify(metrics, times(2)).recordFailure();
        verify(metrics, never()).recordSuccess(anyLong(), anyInt());
        verify(metrics, times(1)).printReport("TEST_EXCEPTION");
    }

    @Test
    void testRunScenario_MalformedJsonFallback() throws Exception {
        // Έλεγχος fallback τιμών όταν λείπουν τα πεδία από το JSON
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{}");
        when(client.sendDispatchRequest(anyInt(), anyInt())).thenReturn(mockResponse);

        scenarioRunner.runScenario("TEST_JSON", 1, 5, 0);

        // Αν λείπει το estimatedArrivalSeconds, το extractInt επιστρέφει 0
        verify(metrics, times(1)).recordSuccess(anyLong(), eq(0));
    }
}
