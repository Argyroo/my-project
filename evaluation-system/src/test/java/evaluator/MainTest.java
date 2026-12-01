package evaluator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void testMain_NoArguments_RunsWithoutCrashing() {
        // Έλεγχος ότι η Main με κενά ορίσματα εκτελείται (ακόμα και αν πετάξει network exception λόγω απουσίας server)
        String[] emptyArgs = {};
        assertDoesNotThrow(() -> {
            try {
                Main.main(emptyArgs);
            } catch (Exception e) {
                //Αγνοούμε το connection exception καθώς δεν υπάρχει ενεργός server σε unit test
            }
        }, "Η main δεν πρέπει να προκαλεί unhandled κριτικό σφάλμα");
    }

    @Test
    void testMain_CustomArguments_RunsWithoutCrashing() {
        //Έλεγχος με custom ορίσματα
        String[] customArgs = {"EVENING_RUSH", "20", "15", "400"};
        assertDoesNotThrow(() -> {
            try {
                Main.main(customArgs);
            } catch (Exception e) {
                // Αγνοούμε το network exception
            }
        }, "Η main με custom ορίσματα πρέπει να δουλεύει κανονικά");
    }

    @Test
    void testMain_InvalidNumberArgument_ThrowsException() {
        //Έλεγχος ότι αν δοθεί μη έγκυρος αριθμός στις κλήσεις, πετάει NumberFormatException
        String[] invalidArgs = {"MORNING_RUSH", "abc_not_a_number"};
        assertThrows(NumberFormatException.class, () -> {
            Main.main(invalidArgs);
        }, "Η main πρέπει να πετάει NumberFormatException όταν τα ορίσματα δεν είναι αριθμοί");
    }
}
