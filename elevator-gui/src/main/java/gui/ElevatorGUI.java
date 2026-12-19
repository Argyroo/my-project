package gui;
import javax.swing.SwingUtilities;

public class ElevatorGUI {
    public static void main(String[] args) {
        ElevatorClient client = new ElevatorClient("http://localhost:8080");

        SwingUtilities.invokeLater(() -> {
            // Create and display the window here
            ElevatorFrame frame = new ElevatorFrame(client,0,  11);
            frame.setVisible(true);
        });
    }
}
