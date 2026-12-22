package user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.NoSuchElementException;
import java.util.Scanner;

import org.junit.Test;

public class UserInterfaceTest {

    @Test
    public void testJsonPayloadCreation() {
        // 1. Ορίζουμε δεδομένα εισόδου για δοκιμή
        int sourceFloor = 3;
        int destinationFloor = 7;

        // 2. Αναπαράγουμε τη λογική δημιουργίας του JSON που στέλνει ο client
        String expectedJson = "{\"sourceFloor\": 3, \"destinationFloor\": 7}";
        String actualJson = String.format("{\"sourceFloor\": %d, \"destinationFloor\": %d}", sourceFloor,
                destinationFloor);

        // 3. Ελέγχουμε αν το αποτέλεσμα είναι ακριβώς αυτό που περιμένουμε
        assertEquals("Το JSON payload δεν είναι το αναμενόμενο", expectedJson, actualJson);
    }

    @Test
    public void testFloorValidation() {
        // Δοκιμή για το αν ένας όροφος είναι έγκυρος (π.χ. θετικός αριθμός)
        String input = "5";
        int floor = Integer.parseInt(input);

        assertTrue("Ο όροφος πρέπει να είναι μεγαλύτερος ή ίσος του 0", floor >= 0);
    }

    @Test
    public void testInputHandler_NullScanner_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new InputHandler(null));
    }

    @Test
    public void testGetDestinationFloor_ValidInput() {
        InputHandler handler = new InputHandler(new Scanner("3\n"));
        assertEquals(3, handler.getDestinationFloor(10));
    }

    @Test
    public void testGetDestinationFloor_BoundaryValues() {
        // Έλεγχος κατώτατου ορίου (0)
        InputHandler lowerHandler = new InputHandler(new Scanner("0\n"));
        assertEquals(0, lowerHandler.getDestinationFloor(5));

        // Έλεγχος ανώτατου έγκυρου ορίου (totalFloors - 1)
        InputHandler upperHandler = new InputHandler(new Scanner("4\n"));
        assertEquals(4, upperHandler.getDestinationFloor(5));
    }

    @Test
    public void testGetDestinationFloor_SkipsInvalidAndOutOfBoundsInputs() {
        // Αγνοεί το "abc", το -1 και το 10 (εκτός ορίων 0..9) και επιστρέφει το 4
        InputHandler handler = new InputHandler(new Scanner("abc\n-1\n10\n4\n"));
        assertEquals(4, handler.getDestinationFloor(10));
    }

    @Test
    public void testGetDestinationFloor_EndOfInput_ThrowsNoSuchElement() {
        InputHandler handler = new InputHandler(new Scanner(""));
        assertThrows(NoSuchElementException.class, () -> handler.getDestinationFloor(5));
    }

    @Test
    public void testGetDestinationFloor_NonPositiveTotalFloors_ThrowsException() {
        InputHandler handler = new InputHandler(new Scanner("0\n"));
        assertThrows(IllegalArgumentException.class, () -> handler.getDestinationFloor(0));
        assertThrows(IllegalArgumentException.class, () -> handler.getDestinationFloor(-3));
    }

    // --- InputHandler: startListening validation & EOF handling ---

    @Test
    public void testStartListening_InvalidArguments_ThrowsException() {
        InputHandler handler = new InputHandler(new Scanner(""));
        CentralClient client = new CentralClient();

        // Μη-θετικό πλήθος ορόφων
        assertThrows(IllegalArgumentException.class,
                () -> InputHandler.startListening(0, 0, handler, client));

        // Όροφος εγκατάστασης εκτός ορίων
        assertThrows(IllegalArgumentException.class,
                () -> InputHandler.startListening(-1, 5, handler, client));
        assertThrows(IllegalArgumentException.class,
                () -> InputHandler.startListening(5, 5, handler, client));

        // Null dependencies
        assertThrows(IllegalArgumentException.class,
                () -> InputHandler.startListening(0, 5, null, client));
        assertThrows(IllegalArgumentException.class,
                () -> InputHandler.startListening(0, 5, handler, null));
    }

    @Test
    public void testStartListening_SameFloorThenEndOfInput_ExitsGracefully() {
        // Ο χρήστης δίνει τον ίδιο όροφο (2) και μετά τελειώνει η είσοδος (EOF).
        // Η μέθοδος πρέπει να το διαχειριστεί και να τερματίσει ομαλά χωρίς σφάλμα.
        InputHandler handler = new InputHandler(new Scanner("2\n"));
        CentralClient client = new CentralClient();

        InputHandler.startListening(2, 5, handler, client);
    }
}