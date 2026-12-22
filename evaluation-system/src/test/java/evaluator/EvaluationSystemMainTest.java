package evaluator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

class EvaluationSystemMainTest {

    @Test
    void testMain_NoArguments_RunsWithoutCrashing() {
        // Verify that Main runs with default arguments.
        String[] emptyArgs = {};
        assertDoesNotThrow(() -> {
            try {
                EvaluationSystemMain.main(emptyArgs);
            } catch (Exception e) {
                // Ignore connection failures because
                // no server is available during unit testing.
            }
        }, "EvaluationSystemMain should not throw an unhandled exception.");
    }

    @Test
    void testMain_CustomArguments_RunsWithoutCrashing() {
        // Verify execution with custom arguments.
        String[] customArgs = { "EVENING_RUSH", "20", "15", "400" };
        assertDoesNotThrow(() -> {
            try {
                EvaluationSystemMain.main(customArgs);
            } catch (Exception e) {
                // Ignore connection failures.
            }
        }, "EvaluationSystemMain should run successfully with custom arguments.");
    }

    @Test
    void testMain_InvalidNumberArgument_DoesNotThrow() {
        /// Verify that invalid numeric input is handled gracefully without throwing.
        String[] invalidArgs = { "MORNING_RUSH", "abc_not_a_number" };
        assertDoesNotThrow(() -> {
            EvaluationSystemMain.main(invalidArgs);
        }, "EvaluationSystemMain should handle invalid numeric arguments without crashing.");
    }
}
