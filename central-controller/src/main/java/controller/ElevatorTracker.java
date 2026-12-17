package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/**
 * Διαχειρίζεται και παρακολουθεί την κατάσταση (τρέχοντα όροφο, θύρα
 * επικοινωνίας)
 * όλων των ανελκυστήρων του συστήματος.
 */
public class ElevatorTracker {
    /**
     * Εσωτερική στατική κλάση που αναπαριστά την κατάσταση ενός μεμονωμένου
     * ανελκυστήρα.
     */
    public static class ElevatorInfo {
        private final String id;
        // Το volatile διασφαλίζει ότι οι αλλαγές ορόφου είναι άμεσα ορατές σε όλα τα
        // threads
        private volatile int currentFloor;
        private final int port;
        private volatile String operationalStatus;

        public ElevatorInfo(String id, int currentFloor, int port) {
            this.id = id;
            this.currentFloor = currentFloor;
            this.port = port;
            this.operationalStatus = "OK";
        }

        public String getId() {
            return this.id;
        }

        public int getCurrentFloor() {
            return this.currentFloor;
        }

        public int getPort() {
            return this.port;
        }

        public String getOperationalStatus() {
            return this.operationalStatus;
        }

        public void setCurrentFloor(int currentFloor) {
            this.currentFloor = currentFloor;
        }

        public void setOperationalStatus(String operationalStatus) {
            this.operationalStatus = operationalStatus;
        }
    }

    private final List<ElevatorInfo> elevators; // Αμετάβλητη λίστα ανελκυστήρων
    private final int maxFloors; // Συνολικό πλήθος ορόφων του κτιρίου (0 έως maxFloors - 1)

    /**
     * υλοποίηση τησ κλάσης ElevatorTracker
     * Αρχικοποιεί το σύστημα παρακολούθησης δημιουργώντας τους ανελκυστήρες.
     * Κάθε ανελκυστήρας παίρνει αναγνωριστικό γράμμα (A, B, C...) και σειριακή θύρα
     * από το 8081.
     */
    public ElevatorTracker(int numbElevators, int maxFloors) {
        if (numbElevators < 2 || numbElevators > 20) {
            throw new IllegalArgumentException("The number of elevators must be between 2 and 20");
        }
        if (maxFloors < 3 || maxFloors > 200) {
            throw new IllegalArgumentException("The number of floors must be between 3 and 200");
        }
        this.maxFloors = maxFloors;
        List<ElevatorInfo> entries = new ArrayList<>();
        for (int i = 0; i < numbElevators; i++) {
            String id = String.valueOf((char) ('A' + i)); // Αντιστοίχιση 0->A, 1->B κ.ο.κ
            int port = 8081 + i;
            entries.add(new ElevatorInfo(id, 0, port)); // Όλοι ξεκινούν από το ισόγειο (0)
        }
        // Κλειδώνουμε τη λίστα ώστε να μην μπορούν να προστεθούν/αφαιρεθούν
        // ανελκυστήρες εκ των υστέρων
        this.elevators = Collections.unmodifiableList(entries);
    }

    /*
     * επιστροφή ολόκληρης της λίστα με τους ανελκυστήρες,
     * ώστε ο αλγόριθμος ανάθεσης να μπορεί να τους εξετάσει όλους για να βρει τον
     * πλησιέστερο.
     */
    public List<ElevatorInfo> getAllElevators() {
        return this.elevators;
    }

    // Μέθοδος αναζήτησης (χωρίς διάκριση πεζών/κεφαλαίων).
    public ElevatorInfo getElevatorById(String id) {
        if (id == null) {
            return null;
        }
        for (ElevatorInfo e : elevators) {
            if (e.getId().equalsIgnoreCase(id)) {
                return e;
            }
        }
        return null;
    }

    // Επιτρέπει την ενημέρωση θέσης όταν ο ανελκυστήρας φτάσει σε όροφο
    public boolean updateFloor(String id, int floor) {
        if (!isValidFloor(floor)) {
            throw new IllegalArgumentException("Invalid floor: " + floor);
        }
        ElevatorInfo elevator = getElevatorById(id);
        if (elevator == null) {
            return false;
        }
        elevator.setCurrentFloor(floor);
        return true;
    }

    /**
     * Ελέγχει αν ο αριθμός ορόφου είναι έγκυρος (από 0/ισόγειο έως maxFloors - 1).
     */
    public boolean isValidFloor(int floor) {
        return floor >= 0 && floor < maxFloors;
    }

    public int getMaxFloors() {
        return maxFloors;
    }
}
