package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.lang.Exception;
import java.util.concurrent.ExecutionException;

public class ElevatorFrame extends JFrame {

    private final ElevatorClient client;
    private final JComboBox<Integer> currentFloorBox;
    private final JTextArea displayArea;

    public ElevatorFrame(ElevatorClient client, int minFloor, int maxFloor) {

        this.client = client;

        currentFloorBox = new JComboBox<>();
        currentFloorBox.setPreferredSize(new Dimension(70, 30));
        currentFloorBox.setFont(new Font("SansSerif", Font.PLAIN, 16));

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setText("Please select a destination floor.");
        displayArea.setRows(2);
        displayArea.setMargin(new Insets(8, 10, 8, 10));
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);

        // Window configuration
        Color backgroundColor = Color.decode("#FCE4EC");
        getContentPane().setBackground(backgroundColor);
        setTitle("Smart Elevators - Γραφικό Τερματικό");
        setSize(600, 500);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Current floor selection panel
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.setBackground(backgroundColor);
        JLabel floorLabel = new JLabel("Select current floor:");
        floorLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        // Populate the dropdown menu
        for (int f = minFloor; f <= maxFloor; f++) {
            currentFloorBox.addItem(f);
        }

        // Add components to the top panel
        topPanel.add(floorLabel);
        topPanel.add(currentFloorBox);

        // Add the top panel to the window
        add(topPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        buttonPanel.setBackground(backgroundColor);
        for (int f = minFloor; f <= maxFloor; f++) {
            CircularButton button = new CircularButton(String.valueOf(f));
            buttonPanel.add(button);

            final int destinationFloor = f;
            button.addActionListener(new ActionListener() {
            @Override
                public void actionPerformed(ActionEvent e) {
                    int sourceFloor = (Integer) currentFloorBox.getSelectedItem();

                    if (sourceFloor == destinationFloor) {
                        displayArea.setText("Please select a different floor.");
                        return;
                    }

                    sendElevatorRequest(sourceFloor, destinationFloor);
                }
            });
        }

        add(buttonPanel, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(displayArea);
        add(scrollPane, BorderLayout.SOUTH);

        topPanel.setOpaque(false);
        buttonPanel.setOpaque(false);
    }

    private void sendElevatorRequest(int sourceFloor, int destinationFloor) {
        displayArea.setText("Requesting elevator...");
        SwingWorker<String, Void> worker = new SwingWorker<String,Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String response = client.requestElevator(sourceFloor, destinationFloor);
                return response;
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    displayArea.setText(response);
                } catch (InterruptedException e) {
                    displayArea.setText("Request was interrupted.");
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    displayArea.setText("Request failed: " + e.getCause());
                }
            }
        }
    }
}
