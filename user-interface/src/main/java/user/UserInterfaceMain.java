package user;

public class UserInterfaceMain {
    /**
     * Το σημείο εισόδου (entry point) της εφαρμογής τερματικού χρήστη (CLI UI).
     * Διαβάζει τον όροφο εγκατάστασης από τα ορίσματα εκτέλεσης (args).
     *
     * @param args Τα ορίσματα γραμμής εντολών. Αναμένεται ο όροφος εγκατάστασης.
     */
    public static void main(String[] args) {
        // Αρχή Fail-fast: Έλεγχος ύπαρξης ορισμάτων
        if (args.length < 1) {
            System.err.println("Σφάλμα: Δεν δόθηκε όροφος εγκατάστασης.");
            System.out.println("Χρήση: java user.UserInterfaceMain <όροφος_εγκατάστασης>");
            System.exit(1);
        }

        int installationFloor;
        try {
            installationFloor = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.err.println("Σφάλμα: Ο όροφος εγκατάστασης πρέπει να είναι έγκυρος ακέραιος αριθμός.");
            System.exit(1);
            return;
        }

        System.out.println("ΤΕΡΜΑΤΙΚΟ ΧΡΗΣΤΗ - ΟΡΟΦΟΣ: " + installationFloor);

        // Κλήση του InputHandler για την ασφαλή λήψη του ορόφου προορισμού
        InputHandler.startListening(installationFloor);
    }
}
