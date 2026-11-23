package elevator;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ElevatorActionsTest {
    ElevatorActions elevator = new ElevatorActions("A", 2, 0, 20);

    // έλεγχος της μεθόδου λήψης αναγνωριστικού ανελκυστήρα
    @Test
    public void testgetID() {
        assertEquals("A", elevator.getId());
    }

    // ελεγχος μεθόδου παραλαβής τρέχοντος ορόφου
    @Test
    public void testgetCurrentfloor() {
        assertEquals(2, elevator.getCurrentfloor());
    }

    // έλεγχος μεθόδου παραλαβής επιθυμητού ορόφου
    @Test
    public void testgetTargetfloor() {
        assertEquals(null, elevator.getTargetfloor());
    }

    // έλεγχος κίνησης προς τα επάνω
    @Test
    public void testMoveup() {
        elevator.moveToFloor(5);
        elevator.step();
        assertEquals(ElevatorActions.Direction.UP, elevator.getDirection());
        assertEquals(ElevatorActions.Status.MOVING, elevator.getStatus());
        assertEquals(Integer.valueOf(5), elevator.getTargetfloor());
        assertEquals(3, elevator.getCurrentfloor());
    }

    // έλεγχος κίνησης προς τα κάτω
    @Test
    public void testMovedown() {
        elevator.moveToFloor(0);
        elevator.step();
        assertEquals(ElevatorActions.Direction.DOWN, elevator.getDirection());
        assertEquals(ElevatorActions.Status.MOVING, elevator.getStatus());
        assertEquals(Integer.valueOf(0), elevator.getTargetfloor());
        assertEquals(1, elevator.getCurrentfloor());
    }

    // έλεγχος ελαχίστου και μεγίστου ορόφου
    @Test
    public void testMinfloor() {
        assertEquals(0, elevator.getMinfloor());
    }

    @Test
    public void testMaxfloor() {
        assertEquals(20, elevator.getMaxfloor());
    }

    @Test
    public void testArrival() {
        elevator.moveToFloor(4);
        elevator.step();
        elevator.step();

        assertEquals(4, elevator.getCurrentfloor());
        assertEquals(ElevatorActions.Direction.IDLE, elevator.getDirection());
        assertEquals(ElevatorActions.Status.STOPPED, elevator.getStatus());
        assertEquals(null, elevator.getTargetfloor());
        assertEquals(true, elevator.isDoorsopen());
    }

    @Test
    public void testStepClosesDoors() {
        elevator.openDoors();
        elevator.moveToFloor(4);

        elevator.step();

        assertEquals(false, elevator.isDoorsopen());
        assertEquals(2, elevator.getCurrentfloor());
        assertEquals(ElevatorActions.Direction.IDLE, elevator.getDirection());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidFloor() {
        elevator.moveToFloor(25);
    }

    @Test
    public void testStops() {
        elevator.moveToFloor(5);
        elevator.step();
        elevator.stop();

        assertEquals(ElevatorActions.Status.STOPPED, elevator.getStatus());
        assertEquals(ElevatorActions.Direction.IDLE, elevator.getDirection());
    }

    @Test
    public void testCloseDoors() {
        elevator.openDoors();
        elevator.closeDoors();

        assertEquals(false, elevator.isDoorsopen());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor() {
        ElevatorActions elevatordummy = new ElevatorActions("A", 25, 0, 20);
    }

    @Test
    public void testAddtrip() {
        elevator.addTrip(4, 10);
        assertEquals(Integer.valueOf(4), elevator.getNextStops().get(0));
        assertEquals(Integer.valueOf(10), elevator.getNextStops().get(1));
    }
}
