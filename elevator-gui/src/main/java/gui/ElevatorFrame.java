package gui;

import javax.swing.*;
import java.awt.*;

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
        for(int f = minFloor; f <= maxFloor; f++) {
            buttonPanel.add(new CircularButton(String.valueOf(f)));
        }

        add(buttonPanel, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(displayArea);
        add(scrollPane, BorderLayout.SOUTH);

        topPanel.setOpaque(false);
        buttonPanel.setOpaque(false);
    }
}
