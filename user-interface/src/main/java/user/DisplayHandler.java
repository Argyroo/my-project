package user;

public class DisplayHandler {

    public static void showResponse(String jsonResponse) {
        if (jsonResponse != null && !jsonResponse.isEmpty()) {
            System.out.println("\n==================================================");
            System.out.println("  ΛΗΨΗ ΑΠΑΝΤΗΣΗΣ ΑΠΟ ΚΕΝΤΡΙΚΟ ΣΥΣΤΗΜΑ");
            System.out.println("  " + jsonResponse);
            System.out.println("==================================================\n");
            
            if (jsonResponse.contains("assignedElevator")) {
                System.out.println("Παρακαλώ κατευθυνθείτε στον θάλαμο που σας υποδείχθηκε!");
            }
        } else {
            System.err.println("Σφάλμα: Δεν ελήφθη έγκυρη απάντηση από το σύστημα.");
        }
    }
}

