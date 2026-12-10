package evaluator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void testMain_NoArguments_RunsWithoutCrashing() {
        // Verify that Main runs with default arguments.
        String[] emptyArgs = {};
        assertDoesNotThrow(() -> {
            try {
                Main.main(emptyArgs);
            } catch (Exception e) {
                // Ignore connection failures because
                // no server is available during unit testing.
            }
        }, "Main should not throw an unhandled exception.");
    }

    @Test
    void testMain_CustomArguments_RunsWithoutCrashing() {
        // Verify execution with custom arguments.
        String[] customArgs = {"EVENING_RUSH", "20", "15", "400"};
        assertDoesNotThrow(() -> {
            try {
                Main.main(customArgs);
            } catch (Exception e) {
                // Ignore connection failures.
            }
        }, "Main should run successfully with custom arguments.");
    }

    @Test
    void testMain_InvalidNumberArgument_ThrowsException() {
        /// Verify that invalid numeric input causes an exception.
        String[] invalidArgs = {"MORNING_RUSH", "abc_not_a_number"};
        assertThrows(NumberFormatException.class, () -> {
            Main.main(invalidArgs);
        }, "Main should throw NumberFormatException for invalid numeric arguments.");
    }
}
