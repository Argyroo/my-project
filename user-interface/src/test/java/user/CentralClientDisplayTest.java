package user;

import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class CentralClientDisplayTest {

    // ================= CENTRAL CLIENT =================

    @Test
    public void testJsonPayloadCreation() {
        CentralClient client = new CentralClient();

        String expectedJson =
                "{\"sourceFloor\":3,\"destinationFloor\":7}";

        String actualJson = client.buildPayload(3, 7);

        assertEquals(expectedJson, actualJson);
    }

    @Test
    public void testFloorValidation() {
        CentralClient client = new CentralClient();

        assertThrows(IllegalArgumentException.class,
                () -> client.buildPayload(-1, 5));

        assertThrows(IllegalArgumentException.class,
                () -> client.buildPayload(2, -1));
    }

    // ================= DISPLAY HANDLER =================

    @Test
    public void testDisplayHandler_ValidResponse() {
        String response =
                "{\"assignedElevator\":\"A\","
                + "\"estimatedWaitingTime\":10}";

        String output = captureStandardOutput(
                () -> DisplayHandler.showResponse(response));

        assertTrue(output.contains("ΛΗΨΗ ΑΠΑΝΤΗΣΗΣ"));
        assertTrue(output.contains("ανελκυστήρα: [A]"));
        assertTrue(output.contains("10 sec"));
    }

    @Test
    public void testDisplayHandler_WithoutWaitingTime() {
        String response =
                "{\"assignedElevator\":\"B\"}";

        String output = captureStandardOutput(
                () -> DisplayHandler.showResponse(response));

        assertTrue(output.contains("ανελκυστήρα: [B]"));
        assertFalse(output.contains("Εκτιμώμενη αναμονή:"));
    }

    @Test
    public void testDisplayHandler_NullResponse() {
        String error = captureErrorOutput(
                () -> DisplayHandler.showResponse(null));

        assertTrue(error.contains("Δεν ελήφθη έγκυρη απάντηση"));
    }

    @Test
    public void testDisplayHandler_EmptyResponse() {
        String error = captureErrorOutput(
                () -> DisplayHandler.showResponse(""));

        assertTrue(error.contains("Δεν ελήφθη έγκυρη απάντηση"));
    }

    @Test
    public void testDisplayHandler_ServerError() {
        String response =
                "{\"error\":\"Invalid floor\"}";

        String error = captureErrorOutput(
                () -> DisplayHandler.showResponse(response));

        assertTrue(error.contains("ΣΦΑΛΜΑ ΑΙΤΗΜΑΤΟΣ"));
        assertTrue(error.contains("Invalid floor"));
    }

    // ================= HELPER METHODS =================

    private String captureStandardOutput(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(
                    output, true, StandardCharsets.UTF_8.name()));

            action.run();

            return output.toString(StandardCharsets.UTF_8.name());

        } catch (java.io.UnsupportedEncodingException e) {
            throw new AssertionError(e);

        } finally {
            System.setOut(originalOut);
        }
    }

    private String captureErrorOutput(Runnable action) {
        PrintStream originalErr = System.err;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setErr(new PrintStream(
                    output, true, StandardCharsets.UTF_8.name()));

            action.run();

            return output.toString(StandardCharsets.UTF_8.name());

        } catch (java.io.UnsupportedEncodingException e) {
            throw new AssertionError(e);

        } finally {
            System.setErr(originalErr);
        }
    }
} 

