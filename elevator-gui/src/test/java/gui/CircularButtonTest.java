package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import org.junit.Test;
import static org.junit.Assert.*;

public class CircularButtonTest {

    @Test
    public void testButtonText() {
        CircularButton button = new CircularButton("5");

        assertEquals("5", button.getText());
    }

    @Test
    public void testGroundFloorButton() {
        CircularButton button = new CircularButton("0");

        assertEquals("0", button.getText());
    }

    @Test
    public void testMultipleDigitFloor() {
        CircularButton button = new CircularButton("11");

        assertEquals("11", button.getText());
    }

    @Test
    public void testPreferredSize() {
        CircularButton button = new CircularButton("1");

        assertEquals(new Dimension(70, 70),
                button.getPreferredSize());
    }

    @Test
    public void testContentArea() {
        CircularButton button = new CircularButton("1");

        assertFalse(button.isContentAreaFilled());
    }

    @Test
    public void testBorderPainting() {
        CircularButton button = new CircularButton("1");

        assertFalse(button.isBorderPainted());
    }

    @Test
    public void testFocusPainting() {
        CircularButton button = new CircularButton("1");

        assertFalse(button.isFocusPainted());
    }

    @Test
    public void testForegroundColor() {
        CircularButton button = new CircularButton("1");

        assertEquals(Color.decode("#4A2635"),
                button.getForeground());
    }

    @Test
    public void testFontSize() {
        CircularButton button = new CircularButton("1");

        assertEquals(24, button.getFont().getSize());
    }

    @Test
    public void testFontStyle() {
        CircularButton button = new CircularButton("1");

        assertEquals(Font.BOLD, button.getFont().getStyle());
    }
}
