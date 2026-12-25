package elevator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ElevatorActions {
    // πεδία της κλάσης Elevator
    public enum Direction {
        UP, DOWN, IDLE
    }

    public enum Status {
        MOVING, STOPPED
    }

    public enum OperationalStatus {
        OK, OVERLOAD, FAULT, OUT_OF_SERVICE
    }

    public enum StopReason {
        PICKUP, DROPOFF, MAINTENANCE, ERROR
    }

    private int passengers;
    private final double capacityKg;
    private double currentLoadKg;
    private final String id;
    private int currentfloor;
    private final int minfloor;
    private final int maxfloor;
    private Integer targetfloor;
    private Direction direction;
    private Status status;
    private OperationalStatus opstatus;
    private StopReason whyItStopped;
    private StopReason targetReason;

    private record Stop(int floor, StopReason reason) {
    }

    private boolean doorsopen;

    // Stores upcoming destinations
    private final Deque<Stop> pendingStops = new ArrayDeque<>();

    // δημιουργία κατασκευαστή
    public ElevatorActions(String id, int currentfloor, int minfloor, int maxfloor) {
        if (id == null || !id.matches("[A-Ta-t]")) {
            throw new IllegalArgumentException("Elevator ID must be from A to T.");
        }
        if (minfloor > maxfloor || currentfloor < minfloor || currentfloor > maxfloor) {
            throw new IllegalArgumentException("Invalid elevator floor configuration.");
        }

        this.id = id.toUpperCase(Locale.ROOT);
        this.passengers = 0;

        // Εχω βαλει όριο 500 κιλά για τωρα το αλλαζουμε αν δε βολευει
        this.capacityKg = 500.0;
        this.currentLoadKg = 0.0;
        this.currentfloor = currentfloor;
        this.targetfloor = null;
        this.minfloor = minfloor;
        this.maxfloor = maxfloor;
        this.direction = Direction.IDLE;
        this.status = Status.STOPPED;
        this.opstatus = OperationalStatus.OK;
        this.whyItStopped = null;
        this.targetReason = null;
        this.doorsopen = false;
    }

    public synchronized int getPassengers() {
        return passengers;
    }

    public double getCapacitykg() {
        return capacityKg;
    }

    public synchronized double getCurrentLoadkg() {
        return currentLoadKg;
    }

    // getters για επικοινωνία μεταξύ κλάσεων
    public String getId() {
        return id;
    }

    public synchronized int getCurrentfloor() {
        return currentfloor;
    }

    public synchronized Integer getTargetfloor() {
        return targetfloor;
    }

    public int getMinfloor() {
        return minfloor;
    }

    public int getMaxfloor() {
        return maxfloor;
    }

    public synchronized Direction getDirection() {
        return direction;
    }

    public synchronized Status getStatus() {
        return status;
    }

    public synchronized OperationalStatus getOperationalStatus() {
        return opstatus;
    }

    public synchronized StopReason getWhyItStopped() {
        return whyItStopped;
    }

    public synchronized StopReason getTargetReason() {
        return targetReason;
    }

    public synchronized boolean isDoorsopen() {
        return doorsopen;
    }

    public synchronized String getDoorState() {
        return doorsopen ? "OPEN" : "CLOSED";
    }

    public synchronized void addPassengers() {
        passengers++;
    }

    public synchronized void subtractPassengers() {
        if (passengers == 0) {
            throw new IllegalStateException(
                    "There are no passengers to remove.");
        }

        passengers--;
    }

    // adds weight of new passengers
    public synchronized void addLoadKg(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0) {
            throw new IllegalStateException("Invalid weight.");
        }
        currentLoadKg += weightKg;

        if (currentLoadKg > capacityKg) {
            opstatus = OperationalStatus.OVERLOAD;
            System.out.println("Over weight capacity.");
        }
    }

    // subtracts weight of new passengers
    public synchronized void subtractLoadKg(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0 || weightKg > currentLoadKg) {
            throw new IllegalStateException("Invalid weight");
        }
        currentLoadKg -= weightKg;

        if (opstatus == OperationalStatus.OVERLOAD && currentLoadKg <= capacityKg) {
            opstatus = OperationalStatus.OK;
        }
    }

    // Adds pickup and destination
    public synchronized void addTrip(int pickupFloor, int destinationFloor) {
        validateFloor(pickupFloor);
        validateFloor(destinationFloor);
        if (pickupFloor == destinationFloor) {
            throw new IllegalArgumentException(
                    "Pickup and destination floors must be different.");
        }
        pendingStops.addLast(new Stop(pickupFloor, StopReason.PICKUP));
        pendingStops.addLast(new Stop(destinationFloor, StopReason.DROPOFF));
    }

    // Queues a destination
    public synchronized void moveToFloor(int floor) {
        moveToFloor(floor, null);
    }

    public synchronized void moveToFloor(int floor, StopReason reason) {
        validateFloor(floor);
        pendingStops.addLast(new Stop(floor, reason));
    }

    // Arrival stops movement and opens doors
    public synchronized void step() {
        // If the cargo is over load capacity the elevator shouldn't make the trip
        if (opstatus != OperationalStatus.OK) {
            stop();
            System.out.println("Elevator cannot move:" + opstatus);
            return;
        }
        if (doorsopen) {
            doorsopen = false;
            return;
        }

        if (targetfloor == null) {
            Stop nextStop = pendingStops.pollFirst();

            if (nextStop == null) {
                stop();
                return;
            }

            targetfloor = nextStop.floor();
            targetReason = nextStop.reason();
        }

        if (currentfloor < targetfloor) {
            direction = Direction.UP;
            status = Status.MOVING;
            currentfloor++;
        } else if (currentfloor > targetfloor) {
            direction = Direction.DOWN;
            status = Status.MOVING;
            currentfloor--;
        }

        if (currentfloor == targetfloor) {
            stop();
            targetfloor = null;
            doorsopen = true;
            whyItStopped = targetReason;
            targetReason = null;
        }
    }

    public synchronized void openDoors() {
        if (status == Status.MOVING) {
            throw new IllegalStateException("Cannot open doors while moving.");
        }
        doorsopen = true;
    }

    public synchronized void closeDoors() {
        doorsopen = false;
    }

    // Does not cancel queued work; a later step can resume movement
    public synchronized void stop() {
        status = Status.STOPPED;
        direction = Direction.IDLE;
    }

    // getter για τις σχεδιασμένες στασεις εκτος απο την ακριβως επομενη
    public synchronized List<Integer> getNextStops() {
        List<Integer> floors = new ArrayList<Integer>();

        for (Stop anotherstop : pendingStops) {
            floors.add(anotherstop.floor);
        }

        return Collections.unmodifiableList(floors);
    }

    // getter για να βλεπουμε όλες τις προγραμματισμενες στασεις
    public synchronized List<Integer> getActiveRoute() {
        List<Integer> route = new ArrayList<>();

        if (targetfloor != null) {
            route.add(targetfloor);
        }

        route.addAll(getNextStops());
        return Collections.unmodifiableList(route);

    }

    // Captures all status fields under the same lock
    public synchronized Map<String, Object> getStatusSnapshot() {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("passengerCount", passengers);
        snapshot.put("capacityKg", capacityKg);
        snapshot.put("currentLoadKg", currentLoadKg);
        snapshot.put("elevatorId", id);
        snapshot.put("currentFloor", currentfloor);
        snapshot.put("targetFloor", targetfloor);
        snapshot.put("direction", direction.name());
        snapshot.put("motionState", status.name());
        snapshot.put("operationalStatus", opstatus.name());
        snapshot.put("doorState", getDoorState());
        snapshot.put("activeRoute", getActiveRoute());
        return Collections.unmodifiableMap(snapshot);
    }

    // Εμφάνιση τρέχουσας κατάστασης ανελκυστήρα
    public void displayStatus() {
        System.out.println(getStatusSnapshot());
    }

    private void validateFloor(int floor) {
        if (floor < minfloor || floor > maxfloor) {
            throw new IllegalArgumentException(
                    "Floor must be between " + minfloor + " and " + maxfloor + ".");
        }
    }

    /** One tick per floor, at least one tick per stop, then one tick to close doors. */
    public synchronized int queueTripAndEstimate(int pickup, int destination) {
        int wait = estimatePickup(pickup);
        addTrip(pickup, destination);
        return wait;
    }

    public synchronized int estimatePickup(int pickup) {
        validateFloor(pickup);
        int seconds = doorsopen ? 1 : 0;
        int position = currentfloor;
        for (int stop : getActiveRoute()) {
            seconds += Math.max(1, Math.abs(position - stop)) + 1;
            position = stop;
        }
        seconds += Math.max(1, Math.abs(position - pickup));
        return seconds;
    }
}
