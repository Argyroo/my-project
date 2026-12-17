package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

//ΜΟΝΑΔΑ ΔΟΚΙΜΩΝ FOR ElevatorTracker
import org.junit.jupiter.api.Test;

class ElevatorTrackerTest {

    @Test
    void testInitializationCreatesValidElevators() {
        ElevatorTracker tracker = new ElevatorTracker(3, 10);
        assertEquals(0, tracker.getElevatorById("A").getCurrentFloor());
        assertNotNull(tracker.getElevatorById("a")); // Ελέγχει και το equalsIgnoreCase
        assertThrows(UnsupportedOperationException.class, () -> tracker.getAllElevators().clear());
        assertEquals(3, tracker.getAllElevators().size());
        assertNotNull(tracker.getElevatorById("A"));
        assertNotNull(tracker.getElevatorById("B"));
        assertNotNull(tracker.getElevatorById("C"));
        assertEquals(8081, tracker.getElevatorById("A").getPort());
    }

    @Test
    void testInvalidConstructorArgumentsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new ElevatorTracker(3, 201));
        assertThrows(IllegalArgumentException.class, () -> new ElevatorTracker(1, 10));
        assertThrows(IllegalArgumentException.class, () -> new ElevatorTracker(21, 10));
        assertThrows(IllegalArgumentException.class, () -> new ElevatorTracker(3, 2));
    }

    @Test
    void testUpdateFloorUpdatesPositionCorrectly() {
        ElevatorTracker tracker = new ElevatorTracker(2, 10);
        assertTrue(tracker.updateFloor("A", 5));
        assertEquals(5, tracker.getElevatorById("A").getCurrentFloor());
        assertFalse(tracker.updateFloor("Z", 3));
    }

    @Test
    void testUpdateFloorOutOfBoundsThrowsException() {
        ElevatorTracker tracker = new ElevatorTracker(2, 10);
        assertThrows(IllegalArgumentException.class, () -> tracker.updateFloor("A", -1));
        assertThrows(IllegalArgumentException.class, () -> tracker.updateFloor("A", 10));
    }
}
