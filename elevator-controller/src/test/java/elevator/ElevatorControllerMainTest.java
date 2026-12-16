package elevator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.beans.Transient;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class ElevatorControllerMainTest {
    @Test
    public void testMissingElevatorID() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));
            ElevatorControllerMain.main(new String[]{});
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
            ElevatorControllerMain.main(new String[]{"Z"});
            assertTrue(output.toString().contains("Invalid elevator ID"));
        } finally {
            System.setOut(originalOut);
        
        }
    }
}

