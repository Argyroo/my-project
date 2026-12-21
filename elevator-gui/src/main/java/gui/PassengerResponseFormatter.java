
package gui;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Μορφοποιεί τις αποκρίσεις του Κεντρικού Ελεγκτή
 * σε κατανοητά μηνύματα για τον επιβάτη.
 */
public final class PassengerResponseFormatter {

    /**
     * Αποτρέπει τη δημιουργία αντικειμένων της κλάσης.
     */
    private PassengerResponseFormatter() {
    }

    /**
     * Μετατρέπει την απόκριση του διακομιστή σε μήνυμα.
     *
     * @param response η απόκριση του διακομιστή
     * @return το μήνυμα που εμφανίζεται στον επιβάτη
     */
    public static String formatPassengerResponse(final String response) {

        if (response.startsWith("HTTP 200 -> ")) {

            Pattern elevatorPattern = Pattern.compile(
                    "\"assignedElevator\"\\s*:\\s*\"([A-Z])\"");

            Pattern waitPattern = Pattern.compile(
                    "\"(?:estimatedWaitSeconds|estimatedArrivalSeconds)\""
                    + "\\s*:\\s*(\\d+)");

            Matcher elevatorMatcher = elevatorPattern.matcher(response);
            Matcher waitMatcher = waitPattern.matcher(response);

            if (elevatorMatcher.find() && waitMatcher.find()) {
                String elevator = elevatorMatcher.group(1);
                String waitTime = waitMatcher.group(1);

                return "Please proceed to elevator " + elevator + ".\n"
                        + "Estimated waiting time: "
                        + waitTime + " seconds.";
            }

            return "Unable to read elevator assignment.";

        } else if (response.startsWith("HTTP 400 ->")) {
            return "Invalid floor selection. Please try again.";

        } else if (response.startsWith("HTTP 503 ->")) {
            return "No elevators are currently available. "
                    + "Please try again later.";

        } else if (response.startsWith("HTTP 500 ->")) {
            return "A system error occurred. Please try again later.";

        } else {
            return "An unexpected response was received.";
        }
    }
}
