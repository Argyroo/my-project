package elevator;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Map;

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
        new ElevatorActions("A", 25, 0, 20);
    }

    @Test
    public void testAddtrip() {
        elevator.addTrip(4, 10);
        assertEquals(Integer.valueOf(4), elevator.getNextStops().get(0));
        assertEquals(Integer.valueOf(10), elevator.getNextStops().get(1));
    }

    @Test
    public void testAddPassengers() {
        elevator.addPassengers();
        elevator.addPassengers();

        assertEquals(2, elevator.getPassengers());
    }

    @Test
    public void testSubtractPassengers() {
        elevator.addPassengers();
        elevator.addPassengers();
        elevator.subtractPassengers();

        assertEquals(1, elevator.getPassengers());
    }

    @Test(expected = IllegalStateException.class)
    public void testSubtractNonexistentPassenger() {
        elevator.subtractPassengers();
    }

    @Test
    public void testAddLoadKg() {
        elevator.addLoadKg(70.0);
        elevator.addLoadKg(80.0);

        assertEquals(150.0, elevator.getCurrentLoadkg(), 0.001);
    }

    @Test
    public void testSubtractLoadKg() {
        elevator.addLoadKg(150.0);
        elevator.subtractLoadKg(70.0);

        assertEquals(80.0, elevator.getCurrentLoadkg(), 0.001);
    }

    @Test(expected = IllegalStateException.class)
    public void testNegativeWeight() {
        elevator.addLoadKg(-50.0);
    }

    @Test(expected = IllegalStateException.class)
    public void testZeroWeight() {
        elevator.addLoadKg(0.0);
    }

    @Test(expected = IllegalStateException.class)
    public void testInfiniteWeight() {
        elevator.addLoadKg(Double.POSITIVE_INFINITY);
    }

    @Test(expected = IllegalStateException.class)
    public void testNaNWeight() {
        elevator.addLoadKg(Double.NaN);
    }

    @Test(expected = IllegalStateException.class)
    public void testSubtractExcessWeight() {
        elevator.addLoadKg(70.0);
        elevator.subtractLoadKg(100.0);
    }

    @Test
    public void testOverload() {
        elevator.addLoadKg(550.0);

        assertEquals(ElevatorActions.OperationalStatus.OVERLOAD,
                elevator.getOperationalStatus());
    }

    @Test
    public void testMaximumCapacity() {
        elevator.addLoadKg(500.0);

        assertEquals(ElevatorActions.OperationalStatus.OK,
                elevator.getOperationalStatus());
    }

    @Test
    public void testMovementWhileOverloaded() {
        elevator.addLoadKg(550.0);
        elevator.moveToFloor(10);
        elevator.step();

        assertEquals(2, elevator.getCurrentfloor());
        assertEquals(ElevatorActions.Status.STOPPED,
                elevator.getStatus());
        assertEquals(ElevatorActions.Direction.IDLE,
                elevator.getDirection());
    }

    @Test
    public void testOverloadRecovery() {
        elevator.addLoadKg(550.0);
        elevator.subtractLoadKg(100.0);

        assertEquals(450.0, elevator.getCurrentLoadkg(), 0.001);
        assertEquals(ElevatorActions.OperationalStatus.OK,
                elevator.getOperationalStatus());
    }

    @Test
    public void testTargetReason() {
        elevator.moveToFloor(5, ElevatorActions.StopReason.PICKUP);
        elevator.step();

        assertEquals(ElevatorActions.StopReason.PICKUP,
                elevator.getTargetReason());
    }

    @Test
    public void testUnspecifiedStopReason() {
        elevator.moveToFloor(5);
        elevator.step();

        assertEquals(null, elevator.getTargetReason());
    }

    @Test
    public void testWhyItStopped() {
        elevator.moveToFloor(4, ElevatorActions.StopReason.DROPOFF);

        elevator.step();
        elevator.step();

        assertEquals(ElevatorActions.StopReason.DROPOFF,
                elevator.getWhyItStopped());
        assertEquals(null, elevator.getTargetReason());
        assertEquals(null, elevator.getTargetfloor());
    }

    @Test
    public void testActiveRoute() {
        elevator.addTrip(5, 10);
        elevator.step();

        assertEquals(Arrays.asList(10),
                elevator.getNextStops());

        assertEquals(Arrays.asList(5, 10),
                elevator.getActiveRoute());
    }

    @Test
    public void testGettersDoNotChangeTarget() {
        elevator.addTrip(5, 10);
        elevator.step();

        elevator.getNextStops();
        elevator.getActiveRoute();
        elevator.getStatusSnapshot();

        assertEquals(Integer.valueOf(5),
                elevator.getTargetfloor());

        assertEquals(ElevatorActions.StopReason.PICKUP,
                elevator.getTargetReason());
    }

    @Test
    public void testStatusSnapshot() {
        Map<String, Object> snapshot = elevator.getStatusSnapshot();

        assertEquals("A", snapshot.get("elevatorId"));
        assertEquals(2, snapshot.get("currentFloor"));
        assertEquals(null, snapshot.get("targetFloor"));
        assertEquals("IDLE", snapshot.get("direction"));
        assertEquals("STOPPED", snapshot.get("motionState"));
        assertEquals("OK", snapshot.get("operationalStatus"));
        assertEquals("CLOSED", snapshot.get("doorState"));
        assertEquals(0, snapshot.get("passengerCount"));
        assertEquals(500.0, snapshot.get("capacityKg"));
        assertEquals(0.0, snapshot.get("currentLoadKg"));
        assertEquals(Arrays.asList(), snapshot.get("activeRoute"));
    }

    @Test
    public void includesEarlierStopsAndDoorClosing() {
        ElevatorActions car = new ElevatorActions("A", 0, 0, 19);
        assertEquals(3, car.queueTripAndEstimate(3, 8));
        assertEquals(13, car.estimatePickup(5));
        assertEquals(java.util.List.of(3, 8), car.getActiveRoute());
        assertEquals(13, car.queueTripAndEstimate(5, 0));
    }

    @Test
    public void sameFloorNeedsOnePickupTick() {
        ElevatorActions car = new ElevatorActions("A", 0, 0, 19);
        assertEquals(1, car.queueTripAndEstimate(0, 8));
    }
}
