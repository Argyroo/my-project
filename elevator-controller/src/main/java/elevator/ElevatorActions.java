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

    private final String id;
    private int currentfloor;
    private final int minfloor;
    private final int maxfloor;
    private Integer targetfloor;
    private Direction direction;
    private Status status;
    private boolean doorsopen;

    // Stores upcoming destinations
    private final Deque<Integer> pendingStops = new ArrayDeque<>();

    // δημιουργία κατασκευαστή
    public ElevatorActions(String id, int currentfloor, int minfloor, int maxfloor) {
        if (id == null || !id.matches("[A-Ta-t]")) {
            throw new IllegalArgumentException("Elevator ID must be from A to T.");
        }
        if (minfloor > maxfloor || currentfloor < minfloor || currentfloor > maxfloor) {
            throw new IllegalArgumentException("Invalid elevator floor configuration.");
        }

        this.id = id.toUpperCase(Locale.ROOT);
        this.currentfloor = currentfloor;
        this.targetfloor = null;
        this.minfloor = minfloor;
        this.maxfloor = maxfloor;
        this.direction = Direction.IDLE;
        this.status = Status.STOPPED;
        this.doorsopen = false;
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

    public synchronized boolean isDoorsopen() {
        return doorsopen;
    }

    public synchronized String getDoorState() {
        return doorsopen ? "OPEN" : "CLOSED";
    }

    // Adds pickup and destination
    public synchronized void addTrip(int pickupFloor, int destinationFloor) {
        validateFloor(pickupFloor);
        validateFloor(destinationFloor);
        if (pickupFloor == destinationFloor) {
            throw new IllegalArgumentException(
                    "Pickup and destination floors must be different.");
        }
        pendingStops.addLast(pickupFloor);
        pendingStops.addLast(destinationFloor);
    }

    // Queues a destination
    public synchronized void moveToFloor(int floor) {
        validateFloor(floor);
        pendingStops.addLast(floor);
    }

    // Closes open doors or moves one floor per step
    // Arrival stops movement and opens doors
    public synchronized void step() {
        if (doorsopen) {
            doorsopen = false;
            return;
        }

        if (targetfloor == null) {
            targetfloor = pendingStops.pollFirst();

            if (targetfloor == null) {
                stop();
                return;
            }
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

    public synchronized List<Integer> getNextStops() {
        return Collections.unmodifiableList(
                new ArrayList<>(pendingStops));
    }

    // Captures all status fields under the same lock
    public synchronized Map<String, Object> getStatusSnapshot() {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("id", id);
        snapshot.put("currentfloor", currentfloor);
        snapshot.put("targetfloor", currentfloor);
        snapshot.put("targetFloor", targetfloor);
        snapshot.put("direction", direction.name());
        snapshot.put("status", status.name());
        snapshot.put("doorState", getDoorState());
        snapshot.put("nextStops", getNextStops());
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
}
