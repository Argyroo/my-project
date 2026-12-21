
package gui;

import javax.swing.SwingUtilities;

/**
 * Εκκινεί τη γραφική διεπαφή χρήστη.
 */
public final class ElevatorGUI {

    /** Ελάχιστος όροφος του κτιρίου. */
    private static final int MIN_FLOOR = 0;

    /** Μέγιστος όροφος του κτιρίου. */
    private static final int MAX_FLOOR = 11;

    /**
     * Αποτρέπει τη δημιουργία αντικειμένων της κλάσης.
     */
    private ElevatorGUI() {
    }

    /**
     * Εκκινεί την εφαρμογή.
     *
     * @param args ορίσματα γραμμής εντολών
     */
    public static void main(final String[] args) {
        ElevatorClient client =
                new ElevatorClient("http://localhost:8080");

        SwingUtilities.invokeLater(() -> {
            ElevatorFrame frame =
                    new ElevatorFrame(client, MIN_FLOOR, MAX_FLOOR);
            frame.setVisible(true);
        });
    }
}

