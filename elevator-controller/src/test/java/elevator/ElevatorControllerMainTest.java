package elevator;

import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.Test;

public class ElevatorControllerMainTest {
    @Test
    public void testMissingElevatorID() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));
            ElevatorControllerMain.main(new String[] {});
            assertTrue(output.toString().contains("Please provide elevator ID"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testInvalidElevatorID() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));
            ElevatorControllerMain.main(new String[] { "Z" });
            assertTrue(output.toString().contains("Invalid elevator ID"));
        } finally {
            System.setOut(originalOut);

        }
    }
}
