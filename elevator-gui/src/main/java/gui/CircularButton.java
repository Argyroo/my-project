
package gui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Κουμπί κυκλικού σχήματος για την επιλογή ορόφου.
 */
public final class CircularButton extends JButton {

    /** Προτιμώμενο μέγεθος κουμπιού. */
    private static final int BUTTON_SIZE = 70;

    /** Μέγεθος γραμματοσειράς. */
    private static final int FONT_SIZE = 24;

    /**
     * Δημιουργεί ένα κυκλικό κουμπί.
     *
     * @param text το κείμενο του κουμπιού
     */
    public CircularButton(final String text) {
        super(text);
        setPreferredSize(new Dimension(BUTTON_SIZE, BUTTON_SIZE));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Color.decode("#4A2635"));
        setFont(new Font("SansSerif", Font.BOLD, FONT_SIZE));
    }

    /**
     * Σχεδιάζει την κυκλική επιφάνεια του κουμπιού.
     *
     * @param g το αντικείμενο γραφικών
     */
    @Override
    protected void paintComponent(final Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int diameter = Math.min(getWidth(), getHeight()) - 2;
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        g2.setColor(Color.decode("#D8A7B1"));
        g2.fillOval(x, y, diameter, diameter);

        g2.setColor(Color.decode("#9E6075"));
        g2.drawOval(x, y, diameter, diameter);

        g2.dispose();
        super.paintComponent(g);
    }
}
