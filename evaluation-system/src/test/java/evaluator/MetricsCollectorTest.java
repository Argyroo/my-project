package evaluator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MetricsCollectorTest {

    private MetricsCollector collector;

    @BeforeEach
    void setUp() {
        // Arxikopoiisi tou collector prin apo kathe test
        collector = new MetricsCollector();
    }

    @Test
    void testRecordSuccessWithoutEstimatedWait() {
        // Elegxos epituximenis katagrafis xoris estimated wait
        assertDoesNotThrow(() -> {
            collector.recordSuccess(150L);
        });
    }

    @Test
    void testRecordSuccessWithEstimatedWait() {
        // Elegxos epituximenis katagrafis me estimated wait
        assertDoesNotThrow(() -> {
            collector.recordSuccess(200L, 5);
        });
    }

    @Test
    void testRecordFailure() {
        // Elegxos katagrafis apotyxhmenis klisis
        assertDoesNotThrow(() -> {
            collector.recordFailure();
        });
    }

    @Test
    void testNegativeResponseTimeThrowsException() {
        // Elegxos oti arnitikos xronos apokrisis petaei IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            collector.recordSuccess(-50L);
        });
    }

    @Test
    void testNegativeEstimatedWaitThrowsException() {
        // Elegxos oti arnitikos xronos anamonis petaei IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            collector.recordSuccess(100L, -2);
        });
    }

    @Test
    void testPrintReportDoesNotCrash() {
        // Elegxos oti i ektiposi anagoras trexei xoris na petaksei kapoio sfalma
        collector.recordSuccess(100L, 3);
        collector.recordFailure();
        
        assertDoesNotThrow(() -> {
            collector.printReport("Test Scenario");
        });
    }
}
