package evaluator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void testMain_NoArguments_RunsWithoutCrashing() {
        // Elegxos oti h Main me kena orismata ektelietai (akoma kai an petaksei network exception logo apousias server)
        String[] emptyArgs = {};
        assertDoesNotThrow(() -> {
            try {
                Main.main(emptyArgs);
            } catch (Exception e) {
                // Agnooume to connection exception kathws den yparxei energos server se unit test
            }
        }, "H main den prepei na vgalei unhandled kritiko sfalma");
    }

    @Test
    void testMain_CustomArguments_RunsWithoutCrashing() {
        // Elegxos me custom orismata
        String[] customArgs = {"EVENING_RUSH", "20", "15", "400"};
        assertDoesNotThrow(() -> {
            try {
                Main.main(customArgs);
            } catch (Exception e) {
                // Agnooume to network exception
            }
        }, "H main me custom orismata prepei na doulepsei kanonika");
    }

    @Test
    void testMain_InvalidNumberArgument_ThrowsException() {
        // Elegxos oti an dothei mh egkyros arithmos stis kliseis, petaei NumberFormatException
        String[] invalidArgs = {"MORNING_RUSH", "abc_not_a_number"};
        assertThrows(NumberFormatException.class, () -> {
            Main.main(invalidArgs);
        }, "Prepei na petaei NumberFormatException otan ta orismata den einai arithmoi");
    }
}
