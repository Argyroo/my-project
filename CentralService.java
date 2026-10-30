package gr.aueb.dmst.elevator;

import java.util.List;

//Περιέχει τη λογική Destination Dispatch.
//Υπολογίζει ποιος ανελκυστήρας είναι ο βέλτιστος για κάθε κλήση.
public class CentralService {

    private final ElevatorTracker tracker;
    private final int maxFloors;

    public CentralService(ElevatorTracker tracker, int maxFloors) {
        this.maxFloors = maxFloors;
        this.tracker = tracker;
    }

    public boolean isValidFloor(int floor) {
        return floor >= 0 && floor < maxFloors;
    }
// Αλγόριθμος Destination Dispatch

    public String assignElevator(int pickupFloor, int destinationFloor) {
        List<ElevatorTracker.ElevatorInfo> elevators = tracker.getAllElevators();
        String bestElevatorId = null;
        int minCost = Integer.MAX_VALUE;

// Αναζήτηση του καλύτερου ανελκυστήρα
        for (ElevatorTracker.ElevatorInfo elevator : elevators) { // Απλός υπολογισμός κόστους (απόσταση από τον όροφο κλήσης)

            int distance = Math.abs(elevator.getCurrentFloor() - pickupFloor);
            if (distance < minCost) {
                minCost = distance;
                bestElevatorId = elevator.getId();
            }
        }
// Εκτυπώνει στην οθόνη ποιο ασανσέρ επιλέχθηκε για την κλήση

        System.out.println("ΑΝΑΘΕΣΗ ΚΛΗΣΗΣ (ΟΡΟΦΟΣ " + pickupFloor + " -> " + destinationFloor + ") ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ: " + bestElevatorId);
        return bestElevatorId;
    }
    /*υπαρχει λογοσ να γυρναμε τον tracker
central service θα κανει ολη την δουλεια
public ElevatorTracker getTracker() {
return tracker;
}
     */
}
