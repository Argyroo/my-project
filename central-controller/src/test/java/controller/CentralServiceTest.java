package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

//ΔΗΜΙΟΥΡΓΙΑ ΜΟΝΑΔΑΣ ΔΟΚΙΜΩΝ for CentralServiceTest
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import exceptions.InvalidFloorException;

class CentralServiceTest {

    private ElevatorTracker tracker;
    private CentralService service;

    @BeforeEach
    void setUp() {
        tracker = new ElevatorTracker(3, 10);
        service = acceptingExcept(java.util.Set.of());
    }

    private CentralService acceptingExcept(java.util.Set<String> offline) {
        return new CentralService(tracker, 10) {
            @Override
            java.util.concurrent.CompletableFuture<Quote> quote(ElevatorTracker.ElevatorInfo e, int floor) {
                return java.util.concurrent.CompletableFuture.completedFuture(
                        new Quote(e, Math.abs(e.getCurrentFloor() - floor)));
            }
            @Override
            int notifyElevatorTrip(ElevatorTracker.ElevatorInfo e, int from, int to) {
                return offline.contains(e.getId()) ? -1 : 7;
            }
        };
    }

    @Test
    void retriesRefusedConnection() throws InvalidFloorException {
        assertEquals("B", acceptingExcept(java.util.Set.of("A")).assignElevator(0, 8));
    }

    @Test
    void failsWhenAllRefuse() {
        var offline = acceptingExcept(java.util.Set.of("A", "B", "C"));
        assertThrows(CentralService.NoElevator.class, () -> offline.assignElevator(0, 8));
    }

    @Test
    void testFindBestElevatorChoosesClosest() {
        tracker.updateFloor("A", 0);
        tracker.updateFloor("B", 7);
        tracker.updateFloor("C", 4);

        ElevatorTracker.ElevatorInfo best = service.findBestElevator(6);
        assertNotNull(best);
        assertEquals("B", best.getId());
    }

    @Test
    void testFindBestElevatorTieBreakerKeepsFirst() {
        tracker.updateFloor("A", 2);
        tracker.updateFloor("B", 6);
        tracker.updateFloor("C", 9);

        // Απόσταση 2 και από τον A και από τον B -> πρέπει να κρατήσει τον A
        ElevatorTracker.ElevatorInfo best = service.findBestElevator(4);
        assertEquals("A", best.getId());
    }

    @Test
    void testAssignElevatorReturnsCorrectId() throws InvalidFloorException {
        tracker.updateFloor("A", 1);
        tracker.updateFloor("B", 8);

        String assigned = service.assignElevator(7, 2);
        assertEquals("B", assigned);
    }

    @ParameterizedTest
    @CsvSource({
            "3, 3",
            "-1, 5",
            "5, -1",
            "2, 12",
            "12, 2"
    })
    void testValidateTripRejectsSameOrInvalidFloors(int fromFloor, int toFloor) {
        assertThrows(InvalidFloorException.class, () -> service.assignElevator(fromFloor, toFloor));
    }

    @Test
    void testFindBestElevatorWhenAlreadyOnPickupFloor() {
        tracker.updateFloor("A", 1);
        tracker.updateFloor("B", 5);
        tracker.updateFloor("C", 9);

        ElevatorTracker.ElevatorInfo best = service.findBestElevator(5);
        assertNotNull(best);
        assertEquals("B", best.getId());
    }

    @Test
    void testAssignElevatorAcceptsBoundaryFloors() throws InvalidFloorException {
        tracker.updateFloor("A", 0);
        tracker.updateFloor("B", 9);

        String assigned = service.assignElevator(0, 9);
        assertEquals("A", assigned);
    }

    @Test
    void testFindBestElevatorWhenAllAtSameFloor() {
        ElevatorTracker.ElevatorInfo best = service.findBestElevator(5);
        assertNotNull(best);
        assertEquals("A", best.getId());
    }

    @Test
    void testConstructorRejectsNonPositiveMaxFloors() {
        assertThrows(IllegalArgumentException.class, () -> new CentralService(tracker, 0));
        assertThrows(IllegalArgumentException.class, () -> new CentralService(tracker, -2));
    }

    @Test
    void forwardsAcceptedEstimate() throws InvalidFloorException {
        assertEquals(7, service.dispatch(1, 8).seconds());
    }

    @Test
    void choosesFasterCarDespiteDistance() throws InvalidFloorException {
        tracker.updateFloor("B", 6);
        var dispatcher = new CentralService(tracker, 10) {
            @Override
            java.util.concurrent.CompletableFuture<Quote> quote(ElevatorTracker.ElevatorInfo e, int floor) {
                return java.util.concurrent.CompletableFuture.completedFuture(
                        new Quote(e, "B".equals(e.getId()) ? 5 : 15));
            }
            @Override
            int notifyElevatorTrip(ElevatorTracker.ElevatorInfo e, int from, int to) { return 5; }
        };
        assertEquals("B", dispatcher.assignElevator(1, 8));
    }
}
