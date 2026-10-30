//Περιέχει τη λογική destination dispatch. Υπολογίζει ποιος ανελκυστήρας είναι ο βέλτιστος για κάθε κλήση.
public class CentralService {
//Με τον tracker γνωριζουμε ανα πασα στιγμη που βρισκεται ο καθε ανελκυστηρας.
//maxFloors o συνολικος αριθμος οροφων του κτιρίου. 
    private final ElevatorTracker tracker;
    private final int maxFloors;
//Constructor
    public CentralService(ElevatorTracker tracker, int maxFloors) {
        this.maxFloors = maxFloors;
        this.tracker = tracker;
    }
//Αλγόριθμος Destination Dispatch
    public String assignElevator(int pickupFloor, int destinationFloor) {
        Map<String, ElevatorTracker.ElevatorInfo> elevators = tracker.getAllElevators();
        String bestElevatorId = null;
        int minCost = Integer.MAX_VALUE;
//Η αναζήτηση του καλύτερου ανελκυστήραs
        for (Map.Entry<String, ElevatorTracker.ElevatorInfo> entry : elevators.entrySet()) {
            ElevatorTracker.ElevatorInfo elevator = entry.getValue();
//Απλός υπολογισμός κόστους (απόσταση από τον όροφο κλήσης)
            int distance = Math.abs(elevator.getCurrentFloor() - pickupFloor);
            if (distance < minCost) {
                minCost = distance;
                bestElevatorId = elevator.getId();
            }
        }
//Εκτυπώνει στην οθόνη ποιο ασανσέρ επιλέχθηκε για την κλήση
     System.out.println("ΑΝΑΘΕΣΗ ΚΛΗΣΗΣ (ΟΡΟΦΟΣ " + pickupFloor + " -> " + destinationFloor + ") ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ: " + bestElevatorId);
        return bestElevatorId;

    }

}
