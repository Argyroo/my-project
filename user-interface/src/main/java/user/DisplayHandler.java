package user;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DisplayHandler {

    public static void showResponse(String jsonResponse) {
        if (jsonResponse == null || jsonResponse.isEmpty()) {
            System.err.println("Σφάλμα: Δεν ελήφθη έγκυρη απάντηση από το σύστημα.");
            return;
        }

        // Αν ο server επέστρεψε σφάλμα (π.χ. άκυρος όροφος)
        if (jsonResponse.contains("\"error\"")) {
            System.err.println("\n[ΣΦΑΛΜΑ ΑΙΤΗΜΑΤΟΣ]: " + jsonResponse + "\n");
            return;
        }

        System.out.println("\n==================================================");
        System.out.println("  ΛΗΨΗ ΑΠΑΝΤΗΣΗΣ ΑΠΟ ΚΕΝΤΡΙΚΟ ΣΥΣΤΗΜΑ");
        System.out.println("  " + jsonResponse);
        System.out.println("==================================================");

        // Εξαγωγή του ID του ανελκυστήρα (π.χ. "A") και του χρόνου αναμονής
        String elevator = extractValue(jsonResponse, "\"assignedElevator\"\\s*:\\s*\"([^\"]+)\"");
        String waitTime = extractValue(jsonResponse, "\"estimatedWaitingTime\"\\s*:\\s*(\\d+)");

        if (elevator != null) {
            System.out.print("-> Παρακαλώ κατευθυνθείτε στον ανελκυστήρα: [" + elevator + "]");
            if (waitTime != null) {
                System.out.print(" (Εκτιμώμενη αναμονή: " + waitTime + " sec)");
            }
            System.out.println("\n");
        }
    }

    private static String extractValue(String json, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }
}
