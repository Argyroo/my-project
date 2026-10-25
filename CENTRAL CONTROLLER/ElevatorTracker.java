import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class ElevatorTracker {
    //εσωτερική κλάση που αναπαριστά εναν ανελκυστήρα
    public static class ElevatorInfo {
        private final String id;
        private int currentfloor;
        private final int port;
        public ElevatorInfo(String id, int currentfloor, int port){
        this.id = id;
        this.currentfloor= currentfloor;
        this.port = port;
        }
    public String getId() {
        return this.id;
    }
    public int getCurrentFloor() {
        return this.currentfloor;
    }
    public int getPort() {
        return this.port;
    } 
    public void setCurrentFloor(int currentfloor) {
        this.currentfloor = currentfloor;
    }
    }

    private final List<ElevatorInfo> elevators = new ArrayList<>(); //λίστα από αντικείμενα τύπου ElevatorInfo
    //υλοποίηση τησ κλασης ElevatorTracker

    public ElevatorTracker(int numbElevators) {
        for(int i=0; i < numbElevators; i++) {
        String id = String.valueOf((char) ('A' + i));
        int port = 8081 + i;
        elevators.add(new ElevatorInfo(id, 0, port)); //δημιουργία ανελκυστήρα και προσθήκη στην λίστα 
        }
    }
     /*επιστροφή ολόκληρης της λίστα με τους ανελκυστήρες,
     ώστε ο αλγόριθμος ανάθεσης να μπορεί να τους εξετάσει όλους για να βρει τον πλησιέστερο.*/
     public List<ElevatorInfo> getAllElevators() {
        return Collections.unmodifiableList(elevators);
    }
    //Μέθοδος αναζήτησης
    public ElevatorInfo getElevatorById(String id) {
        for (ElevatorInfo e : elevators) {
            if (e.getId().equalsIgnoreCase(id)) {
                return e;
            }
        }
        return null;
    }
    //Επιτρέπει την ενημέρωση θέσης όταν ο ανελκυστήρας φτάσει σε όροφο 
    public void updateFloor(String id, int floor) {
        ElevatorInfo elevator = getElevatorById(id);
        if (elevator != null) {
            elevator.setCurrentFloor(floor);
        }
    }
}
