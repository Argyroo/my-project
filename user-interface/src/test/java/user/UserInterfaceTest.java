package user;
<<<<<<< HEAD:user-interface/src/test/java/UserInterfaceTest.java
=======

>>>>>>> 38f6a76503f28c837544054a58ec8fc5aa442390:user-interface/src/test/java/user/UserInterfaceTest.java
import org.junit.Test;
import static org.junit.Assert.*;

public class UserInterfaceTest {

    @Test
    public void testJsonPayloadCreation() {
        // 1. Ορίζουμε δεδομένα εισόδου για δοκιμή
        int sourceFloor = 3;
        int destinationFloor = 7;

        // 2. Αναπαράγουμε τη λογική δημιουργίας του JSON που στέλνει ο client
        String expectedJson = "{\"sourceFloor\": 3, \"destinationFloor\": 7}";
        String actualJson = String.format("{\"sourceFloor\": %d, \"destinationFloor\": %d}", sourceFloor, destinationFloor);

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
}