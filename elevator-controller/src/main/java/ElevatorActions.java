public class ElevatorActions {
    //πεδια της κλάσης Elevator 
    private final String id;
    private int currentfloor;
    private final int minfloor;
    private final int maxfloor;
    private String direction;
    private String status;
    private boolean doorsopen;

    //δημιουργία κατασκευαστή
    public ElevatorActions(String id, int currentfloor, int minfloor, int maxfloor) {
        if (minfloor > maxfloor || currentfloor < minfloor || currentfloor > maxfloor) {
            throw new IllegalArgumentException("Invalid elevator floors.");
        }

        this.id = id;
        this.currentfloor = currentfloor;
        this.minfloor = minfloor;
        this.maxfloor = maxfloor;
        this.direction = "NONE";
        this.status = "IDLE";
        this.doorsopen = false;
    }
    //getters για επικοινωνία μεταξύ κλάσεων
    public String getId() {
        return id;
    }
    
    public int getCurrentfloor() {
        return currentfloor;
    }
    
    public int getMinfloor() {
        return minfloor;
    }
    
    public int getMaxfloor() {
        return maxfloor;
    }
    
    public String getDirection() {
        return direction;
    }
    
    public String getStatus() {
        return status;
    }
    
    public boolean isDoorsopen() {
        return doorsopen;
    }
    //μετακίνηση του ανελκυστηρα ενα όροφο πανω
    public void moveUp() {
        if (currentfloor + 1 <= maxfloor && !doorsopen && !direction.equals("DOWN")){
            direction = "UP";
            status = "MOVING";
            currentfloor++;
        }
    }
    //μετακίνηση ανελκυστήρα έναν όροφο κάτω
    public void moveDown() {
        if (currentfloor - 1 >= minfloor && !doorsopen && !direction.equals("UP")){
            direction = "DOWN";
            status = "MOVING";
            currentfloor = currentfloor - 1;
        }
    }
    //οι πόρτες ανοίγουν μόνο όταν ο ανελκυστήρας είναι στάσιμος
    public void openDoors() {
        if (!status.equals("MOVING")) {
            doorsopen = true;
            status = "STOPPED";
        }
    }
    //κλείσιμο πορτών ανελκυστήρα
    public void closeDoors() {
        doorsopen = false;
    }
    //στάση ανελκυστήρα
    public void stop(){
        status = "STOPPED";
        direction = "NONE";
    }
    //μετακίνηση του ανελκυστήρα σε συγκεκριμένο όροφο
    public void moveToFloor(int floor) {
        if (floor < minfloor || floor > maxfloor || doorsopen) {
            System.out.println("Cannot move to floor.");
            return;
        }

        if (currentfloor < floor && direction.equals("DOWN")) {
            stop();
        } else if (currentfloor > floor && direction.equals("UP")) {
            stop();
        }

        if (currentfloor < floor) {
            while (currentfloor < floor) {
                moveUp();
            }
        } else if (currentfloor > floor){
            while (currentfloor > floor){
                moveDown();
            } 
        }

        stop();

    }
    // Εμφάνιση κατάστασης, του ορόφου που βρίσκεται και κατεύθυνσης
    public void displayStatus() {
        System.out.println("Elevator ID: " + id);
        System.out.println("Current floor: " + currentfloor);
        System.out.println("Elevator status: " + status);
        System.out.println("Elevator direction: " + direction);
    }
}
