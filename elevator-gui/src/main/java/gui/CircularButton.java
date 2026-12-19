package gui;

import javax.swing.*;
import java.awt.*;

public class CircularButton extends JButton {

    public CircularButton(String text) {
        super(text);

        setPreferredSize(new Dimension(70, 70));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(new Font("SansSerif", Font.BOLD, 24));

        // Dark plum numbers
        setForeground(Color.decode("#4A2635"));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int diameter = Math.min(getWidth(), getHeight()) - 2;
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        // Dusty rose background
        g2.setColor(Color.decode("#D8A7B1"));
        g2.fillOval(x, y, diameter, diameter);

        // Darker rose outline
        g2.setColor(Color.decode("#9E6075"));
        g2.drawOval(x, y, diameter, diameter);

        g2.dispose();

        super.paintComponent(g);
    }
}