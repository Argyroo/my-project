package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.ExecutionException;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Γραφικό τερματικό για την επιλογή ορόφου
 * και την ανάθεση ανελκυστήρα στον επιβάτη.
 */
public class ElevatorFrame extends JFrame {

    /** Πλάτος παραθύρου. */
    private static final int WINDOW_WIDTH = 600;

    /** Ύψος παραθύρου. */
    private static final int WINDOW_HEIGHT = 500;

    /** Πλάτος αναπτυσσόμενου μενού. */
    private static final int COMBO_BOX_WIDTH = 70;

    /** Ύψος αναπτυσσόμενου μενού. */
    private static final int COMBO_BOX_HEIGHT = 30;

    /** Μέγεθος γραμματοσειράς. */
    private static final int FONT_SIZE = 16;

    /** Κατακόρυφο περιθώριο περιοχής μηνυμάτων. */
    private static final int VERTICAL_MARGIN = 8;

    /** Οριζόντιο περιθώριο περιοχής μηνυμάτων. */
    private static final int HORIZONTAL_MARGIN = 10;

    /** Απόσταση μεταξύ των στοιχείων του παραθύρου. */
    private static final int COMPONENT_GAP = 10;

    /** Αριθμός στηλών του πίνακα κουμπιών. */
    private static final int BUTTON_COLUMNS = 3;

    /** Αριθμός γραμμών της περιοχής μηνυμάτων. */
    private static final int DISPLAY_ROWS = 2;

    /** Πελάτης HTTP για επικοινωνία με τον Κεντρικό Ελεγκτή. */
    private final ElevatorClient client;

    /** Προαιρετική ενέργεια καθαρισμού κατά το κλείσιμο του παραθύρου. */
    private final Runnable onCloseAction;

    /** Μενού επιλογής τρέχοντος ορόφου. */
    private final JComboBox<Integer> currentFloorBox;

    /** Περιοχή εμφάνισης μηνυμάτων προς τον επιβάτη. */
    private final JTextArea displayArea;

    /** Δηλώνει αν βρίσκεται σε εξέλιξη κάποιο αίτημα. */
    private boolean requestInProgress = false;

    /** Ταχύτητα κατακόρυφης κύλισης. */
    private static final int SCROLL_UNIT_INCREMENT = 24;

    /**
     * Δημιουργεί το γραφικό τερματικό του ανελκυστήρα.
     *
     * @param elevatorClient ο πελάτης HTTP
     * @param minFloor ο ελάχιστος όροφος
     * @param maxFloor ο μέγιστος όροφος
     */
    public ElevatorFrame(final ElevatorClient elevatorClient,
            final int minFloor, final int maxFloor) {
        this(elevatorClient, minFloor, maxFloor, null);
    }

    /**
     * Δημιουργεί το γραφικό τερματικό του ανελκυστήρα με callback κλεισίματος.
     *
     * @param elevatorClient ο πελάτης HTTP
     * @param minFloor ο ελάχιστος όροφος
     * @param maxFloor ο μέγιστος όροφος
     * @param closeAction προαιρετική ενέργεια κατά το κλείσιμο του παραθύρου
     */
    public ElevatorFrame(final ElevatorClient elevatorClient,
            final int minFloor, final int maxFloor,
            final Runnable closeAction) {

        this.client = elevatorClient;
        this.onCloseAction = closeAction;

        currentFloorBox = new JComboBox<>();
        currentFloorBox.setPreferredSize(
                new Dimension(COMBO_BOX_WIDTH, COMBO_BOX_HEIGHT));
        currentFloorBox.setFont(
                new Font("SansSerif", Font.PLAIN, FONT_SIZE));

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setText("Please select a destination floor.");
        displayArea.setRows(DISPLAY_ROWS);
        displayArea.setMargin(new Insets(
                VERTICAL_MARGIN, HORIZONTAL_MARGIN,
                VERTICAL_MARGIN, HORIZONTAL_MARGIN));
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);

        // Window configuration
        Color backgroundColor = Color.decode("#FCE4EC");
        getContentPane().setBackground(backgroundColor);
        setTitle("Smart Elevators - Γραφικό Τερματικό");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setLayout(new BorderLayout(COMPONENT_GAP, COMPONENT_GAP));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(final WindowEvent e) {
                if (onCloseAction != null) {
                    onCloseAction.run();
                }
            }
        });

        // Current floor selection panel
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.setBackground(backgroundColor);

        JLabel floorLabel = new JLabel("Select current floor:");
        floorLabel.setFont(
                new Font("SansSerif", Font.BOLD, FONT_SIZE));

        // Populate the dropdown menu
        for (int f = minFloor; f <= maxFloor; f++) {
            currentFloorBox.addItem(f);
        }

        // Add components to the top panel
        topPanel.add(floorLabel);
        topPanel.add(currentFloorBox);

        // Add the top panel to the window
        add(topPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(
                0, BUTTON_COLUMNS, COMPONENT_GAP, COMPONENT_GAP));
        buttonPanel.setBackground(backgroundColor);

        // Create the necessary number of buttons
        for (int f = minFloor; f <= maxFloor; f++) {
            CircularButton button =
                    new CircularButton(String.valueOf(f));
            buttonPanel.add(button);

            final int destinationFloor = f;

            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(final ActionEvent e) {
                    if (requestInProgress) {
                        return;
                    }

                    int sourceFloor =
                            (Integer) currentFloorBox.getSelectedItem();

                    if (sourceFloor == destinationFloor) {
                        displayArea.setText(
                                "Please select a different floor.");
                        return;
                    }

                    sendElevatorRequest(sourceFloor, destinationFloor);
                }
            });
        }

        // Προσθήκη δυνατότητας κύλισης για κτίρια
        // με μεγάλο αριθμό ορόφων.
        JScrollPane floorsPane = new JScrollPane(buttonPanel);

        // Ρύθμιση ταχύτητας κατακόρυφης κύλισης.
        floorsPane.getVerticalScrollBar()
        .setUnitIncrement(SCROLL_UNIT_INCREMENT);

        // Διατήρηση του χρώματος φόντου.
        floorsPane.getViewport().setBackground(backgroundColor);

        // Τοποθέτηση του πίνακα ορόφων στο κέντρο.
        add(floorsPane, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(displayArea);
        add(scrollPane, BorderLayout.SOUTH);

        topPanel.setOpaque(false);
        buttonPanel.setOpaque(false);
    }

    /**
     * Ενημερώνει το μήνυμα οθόνης από εξωτερική πηγή με ασφάλεια στο EDT.
     *
     * @param message το μήνυμα προς εμφάνιση
     */
    public void updateDisplayMessage(final String message) {
        final String safeMessage = (message == null || message.isBlank())
                ? "Άγνωστη απάντηση"
                : message.trim();
        SwingUtilities.invokeLater(() -> displayArea.setText(safeMessage));
    }

    /**
     * Αποστέλλει ασύγχρονα αίτημα ανάθεσης ανελκυστήρα.
     *
     * @param sourceFloor ο όροφος εκκίνησης
     * @param destinationFloor ο όροφος προορισμού
     */
    private void sendElevatorRequest(final int sourceFloor,
            final int destinationFloor) {

        requestInProgress = true;
        displayArea.setText("Requesting elevator...");

        SwingWorker<String, Void> worker =
                new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() throws Exception {
                return client.requestElevator(sourceFloor, destinationFloor);
            }

            @Override
            protected void done() {
                try {
                    String response = get();

                    displayArea.setText(
                            PassengerResponseFormatter
                                    .formatPassengerResponse(response));

                } catch (InterruptedException e) {
                    displayArea.setText("Request was interrupted.");
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {
                    displayArea.setText(
                            "Unable to communicate with the system. "
                            + "Please try again later.");

                } finally {
                    requestInProgress = false;
                }
            }
        };

        worker.execute();
    }
}