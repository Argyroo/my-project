package controller;

import java.util.List;
import java.util.Objects;

//Περιέχει τη λογική Destination Dispatch.
//Υπολογίζει ποιος ανελκυστήρας είναι ο βέλτιστος για κάθε κλήση.
public class CentralService {

    private final ElevatorTracker tracker;
    private final int maxFloors;

    public CentralService(ElevatorTracker tracker, int maxFloors) {
        this.tracker = Objects.requireNonNull(
                tracker, "ElevatorTracker must not be null.");
        if (maxFloors != tracker.getNumberOfFloors()) {
            throw new IllegalArgumentException(
                    "CentralService and ElevatorTracker must use "
                            + "the same number of floors.");
        }
        this.maxFloors = maxFloors;
    }

    public boolean isValidFloor(int floor) {
        return floor >= 0 && floor < maxFloors;
    }
// Αλγόριθμος Destination Dispatch

    public String assignElevator(int pickupFloor, int destinationFloor) {
        validateTrip(pickupFloor, destinationFloor);
        String bestElevatorId = null;
        int minDistance = Integer.MAX_VALUE;
 
// Αναζήτηση του καλύτερου ανελκυστήρα
        for (ElevatorTracker.ElevatorInfo elevator : tracker.getAllElevators()) {
            int currentFloor = elevator.getCurrentFloor();
            if (!isValidFloor(currentFloor)) { continue; }
            int distance = Math.abs(currentFloor - pickupFloor);
            // On equal distance, keep the first elevator.
            if (distance < minDistance) {
                minDistance = distance;
                bestElevatorId = elevator.getId();
            }
        }
        if (bestElevatorId == null) {
            throw new IllegalStateException(
                    "No elevator with a valid recorded position was found.");
        }

// Εκτυπώνει στην οθόνη ποιο ασανσέρ επιλέχθηκε για την κλήση

        System.out.println("ΑΝΑΘΕΣΗ ΚΛΗΣΗΣ (ΟΡΟΦΟΣ " + pickupFloor + " -> " + destinationFloor + ") ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ: " + bestElevatorId);
        return bestElevatorId;
    }
<<<<<<< HEAD
    
    private void validateTrip(int pickupFloor, int destinationFloor) {
        if (!isValidFloor(pickupFloor)) {
            throw new IllegalArgumentException(
                    "Invalid pickup floor: " + pickupFloor);
        }
        if (!isValidFloor(destinationFloor)) {
            throw new IllegalArgumentException(
                    "Invalid destination floor: " + destinationFloor);
        }
        if (pickupFloor == destinationFloor) {
            throw new IllegalArgumentException(
                    "Pickup and destination floors must be different.");
        }
    }
 
    public ElevatorTracker getTracker() { return tracker; }
    public int getMaxFloors() { return maxFloors; }
=======
    /*υπαρχει λογοσ να γυρναμε τον tracker
το central service θα κανει ολη την δουλεια
public ElevatorTracker getTracker() {
return tracker;
}
     */
>>>>>>> 1de8221e18416217a859f4333b3e43f13a8d1831
}
