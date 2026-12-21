package gui;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class PassengerResponseFormatterTest {

    @Test
    public void testSuccessfulAssignment() {
        String response = "HTTP 200 -> "
                + "{\"assignedElevator\":\"A\","
                + "\"estimatedWaitSeconds\":10}";

        String expected = "Please proceed to elevator A.\n"
                + "Estimated waiting time: 10 seconds.";

        assertEquals(expected,
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testDifferentElevatorAssignment() {
        String response = "HTTP 200 -> "
                + "{\"assignedElevator\":\"C\","
                + "\"estimatedWaitSeconds\":25}";

        String expected = "Please proceed to elevator C.\n"
                + "Estimated waiting time: 25 seconds.";

        assertEquals(expected,
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testEstimatedArrivalSeconds() {
        String response = "HTTP 200 -> "
                + "{\"assignedElevator\":\"B\","
                + "\"estimatedArrivalSeconds\":10}";

        String expected = "Please proceed to elevator B.\n"
                + "Estimated waiting time: 10 seconds.";

        assertEquals(expected,
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testZeroWaitingTime() {
        String response = "HTTP 200 -> "
                + "{\"assignedElevator\":\"A\","
                + "\"estimatedWaitSeconds\":0}";

        String expected = "Please proceed to elevator A.\n"
                + "Estimated waiting time: 0 seconds.";

        assertEquals(expected,
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testResponseWithWhitespace() {
        String response = "HTTP 200 -> "
                + "{\"assignedElevator\" : \"B\", "
                + "\"estimatedWaitSeconds\" : 15}";

        String expected = "Please proceed to elevator B.\n"
                + "Estimated waiting time: 15 seconds.";

        assertEquals(expected,
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testInvalidFloorSelection() {
        String response = "HTTP 400 -> {}";

        assertEquals(
                "Invalid floor selection. Please try again.",
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testNoAvailableElevators() {
        String response = "HTTP 503 -> {}";

        assertEquals(
                "No elevators are currently available. Please try again later.",
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testInternalServerError() {
        String response = "HTTP 500 -> {}";

        assertEquals(
                "A system error occurred. Please try again later.",
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testUnexpectedStatusCode() {
        String response = "HTTP 404 -> {}";

        assertEquals(
                "An unexpected response was received.",
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testMissingElevator() {
        String response = "HTTP 200 -> "
                + "{\"estimatedWaitSeconds\":10}";

        assertEquals(
                "Unable to read elevator assignment.",
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testMissingWaitingTime() {
        String response = "HTTP 200 -> "
                + "{\"assignedElevator\":\"A\"}";

        assertEquals(
                "Unable to read elevator assignment.",
                PassengerResponseFormatter.formatPassengerResponse(response));
    }

    @Test
    public void testMalformedResponse() {
        String response = "HTTP 200 -> Invalid JSON";

        assertEquals(
                "Unable to read elevator assignment.",
                PassengerResponseFormatter.formatPassengerResponse(response));
    }
}
