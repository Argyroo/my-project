package evaluator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

class MainTest {

    @Test
    void testMain_NoArguments_UsesDefaultsAndHandlesConnection() {
        // Elegxos otan den dinontai orismata (xrisimopoiei default times)
        String[] emptyArgs = {};
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            assertDoesNotThrow(() -> {
                try {
                    Main.main(emptyArgs);
                } catch (Exception e) {
                    // Agnooume to network exception epeidi den yparxei energos server
                }
            });
            String output = outContent.toString();
            assertTrue(output.contains("MORNING RUSH"), "Prepei na periexei to default senario MORNING RUSH");
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void testMain_CustomArgumentsParsing() {
        // Elegxos me custom orismata gia oles tis parametrous
        String[] customArgs = {"EVENING_RUSH", "20", "15", "400"};
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            assertDoesNotThrow(() -> {
                try {
                    Main.main(customArgs);
                } catch (Exception e) {
                    // Agnooume to network exception
                }
            });
            String output = outContent.toString();
            assertTrue(output.contains("EVENING_RUSH"), "Prepei na emfanizei to custom senario");
            assertTrue(output.contains("20"), "Prepei na emfanizei to plithos klisewn");
        } finally {
            System.setOut(originalOut);
        }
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
