package evaluator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MetricsCollectorTest {

    private MetricsCollector collector;

    @BeforeEach
    void setUp() {
        // Initialize collector before every test.
        collector = new MetricsCollector();
    }

    @Test
    void testRecordSuccessWithoutEstimatedWait() {
        // Verify successful recording without estimated wait time.
        assertDoesNotThrow(() -> {
            collector.recordSuccess(150L);
        });
    }

    @Test
    void testRecordSuccessWithEstimatedWait() {
        // Verify successful recording with estimated wait time.
        assertDoesNotThrow(() -> {
            collector.recordSuccess(200L, 5);
        });
    }

    @Test
    void testRecordFailure() {
        // Verify failed request recording.
        assertDoesNotThrow(() -> {
            collector.recordFailure();
        });
    }

    @Test
    void testNegativeResponseTimeThrowsException() {
        // Verify negative response time validation.
        assertThrows(IllegalArgumentException.class, () -> {
            collector.recordSuccess(-50L);
        });
    }

    @Test
    void testNegativeEstimatedWaitThrowsException() {
        // Verify negative waiting time validation.
        assertThrows(IllegalArgumentException.class, () -> {
            collector.recordSuccess(100L, -2);
        });
    }

    @Test
    void testPrintReportDoesNotCrash() {
        // Verify report generation.
        collector.recordSuccess(100L, 3);
        collector.recordFailure();

        assertDoesNotThrow(() -> {
            collector.printReport("Test Scenario");
        });
    }
}
