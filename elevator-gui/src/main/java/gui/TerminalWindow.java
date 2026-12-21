package gui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
/**
 * Παράθυρο Swing για επιλογή ορόφου προορισμού από τον επιβάτη
 * και εμφάνιση ανάθεσης ανελκυστήρα μέσα στο πακέτο {@code gui}.
 */
public class TerminalWindow extends JFrame {
private final int installationFloor;
    private final int maxFloor;
    private final BiFunction<Integer, Integer, String> dispatchFunction;
    private final Runnable onCloseAction;

    private final JTextField destinationField;
    private final JButton submitButton;
    private final JLabel statusLabel;

    public TerminalWindow(
            final int installationFloor,
            final int maxFloor,
            final BiFunction<Integer, Integer, String> dispatchFunction,
            final Runnable onCloseAction) {
        super("Τερματικό Ανελκυστήρα - Όροφος " + installationFloor);

        if (installationFloor < 0) {
            throw new IllegalArgumentException("installationFloor must be >= 0");
        }
        if (maxFloor < installationFloor) {
            throw new IllegalArgumentException("maxFloor must be >= installationFloor");
        }

        this.installationFloor = installationFloor;
        this.maxFloor = maxFloor;
        this.dispatchFunction = Objects.requireNonNull(
                dispatchFunction, "dispatchFunction must not be null"
        );
        this.onCloseAction = onCloseAction;

        this.destinationField = new JTextField(8);
        this.submitButton = new JButton("Κλήση");
        this.statusLabel = new JLabel(
                "Εισάγετε όροφο προορισμού (0 - " + maxFloor + ")",
                SwingConstants.CENTER
        );

        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 210);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(final WindowEvent e) {
                if (onCloseAction != null) {
                    onCloseAction.run();
                }
            }
        });

        JLabel headerLabel = new JLabel(
                "Τρέχων όροφος τερματικού: " + installationFloor,
                SwingConstants.CENTER
        );
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 15f));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        add(headerLabel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        inputPanel.add(new JLabel("Όροφος προορισμού:"));
        inputPanel.add(destinationField);
        inputPanel.add(submitButton);
        add(inputPanel, BorderLayout.CENTER);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 14, 12));
        add(statusLabel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> handleSubmit());
        destinationField.addActionListener(e -> handleSubmit());
    }

    private void handleSubmit() {
        String rawText = destinationField.getText().trim();
        int destinationFloor;

        try {
            destinationFloor = Integer.parseInt(rawText);
        } catch (NumberFormatException ex) {
            statusLabel.setText("Σφάλμα: Εισάγετε έγκυρο ακέραιο αριθμό.");
            return;
        }

        if (destinationFloor < 0 || destinationFloor > maxFloor) {
            statusLabel.setText(
                    "Σφάλμα: Ο όροφος πρέπει να είναι μεταξύ 0 και " + maxFloor + "."
            );
            return;
        }

        if (destinationFloor == installationFloor) {
            statusLabel.setText("Βρίσκεστε ήδη στον όροφο " + installationFloor + ".");
            return;
        }

        setInputEnabled(false);
        statusLabel.setText("Αποστολή αιτήματος...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                return dispatchFunction.apply(installationFloor, destinationFloor);
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    statusLabel.setText("Κατευθυνθείτε στον Ανελκυστήρα [" + response + "]");
                    destinationField.setText("");
                } catch (Exception ex) {
                    statusLabel.setText("Σφάλμα επικοινωνίας με το κεντρικό σύστημα.");
                } finally {
                    setInputEnabled(true);
                    destinationField.requestFocusInWindow();
                }
            }
        };
        worker.execute();
    }

    private void setInputEnabled(final boolean enabled) {
        destinationField.setEnabled(enabled);
        submitButton.setEnabled(enabled);
    }

    public void updateStatus(final String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }

    public static void open(
            final int installationFloor,
            final int maxFloor,
            final ElevatorClient client,
            final Runnable onCloseAction,
            final AtomicReference<TerminalWindow> windowRef) {
        Objects.requireNonNull(client, "client must not be null");

        BiFunction<Integer, Integer, String> dispatch = (origin, destination) -> {
            try {
                return client.requestElevator(origin, destination);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        };

        SwingUtilities.invokeLater(() -> {
            TerminalWindow window = new TerminalWindow(
                    installationFloor, maxFloor, dispatch, onCloseAction
            );
            if (windowRef != null) {
                windowRef.set(window);
            }
            window.setVisible(true);
        });
    }
}

