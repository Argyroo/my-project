package gui;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Εκκινεί τη γραφική διεπαφή χρήστη.
 */
public final class ElevatorGUI {

    /** Ελάχιστος όροφος του κτιρίου. */
    private static final int MIN_FLOOR = 0;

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
        ElevatorClient client = new ElevatorClient("http://localhost:8080");
        final int totalFloors;
        // Ανάκτηση της διαμόρφωσης του κτιρίου.
        try {

            totalFloors = client.getTotalFloors();

        } catch (IOException e) {

            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Αδυναμία ανάκτησης της διαμόρφωσης.\n"
                            + "Ελέγξτε τον κεντρικό ελεγκτή "
                            + "στο localhost:8080.\n"
                            + e.getMessage(),
                    "Σφάλμα επικοινωνίας",
                    JOptionPane.ERROR_MESSAGE));

            return;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println(
                    "Η επικοινωνία με το κεντρικό σύστημα διακόπηκε.");

            return;
        }

        // Υπολογισμός του τελευταίου έγκυρου ορόφου.
        final int maxFloor = totalFloors - 1;

        // Δημιουργία της γραφικής διεπαφής.
        SwingUtilities.invokeLater(() -> {

            ElevatorFrame frame = new ElevatorFrame(
                    client,
                    MIN_FLOOR,
                    maxFloor);

            frame.setVisible(true);
        });
    }
}
