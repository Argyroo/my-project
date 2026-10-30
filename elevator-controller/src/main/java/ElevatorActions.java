public class ElevatorActions {
    //πεδια της κλάσης Elevator 
    private final String id;
    private int currentfloor;
    private Integer targetfloor;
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
        this.targetfloor = null;
        this.minfloor = minfloor;
        this.maxfloor = maxfloor;
        this.direction = "IDLE";
        this.status = "STOPPED";
        this.doorsopen = false;
    }
    //getters για επικοινωνία μεταξύ κλάσεων
    public String getId() {
        return id;
    }
    
    public int getCurrentfloor() {
        return currentfloor;
    }

    public Integer getTargetfloor() {
        return targetfloor;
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

    public String getDoorState() {
        if (doorsopen == true) {
            return "OPEN";
        } else {
            return "CLOSED";
        }
    }
    //στάση ανελκυστήρα
    public void stop(){
        status = "STOPPED";
        direction = "IDLE";
    }
    //μετακίνηση του ανελκυστήρα σε συγκεκριμένο όροφο
    public void moveToFloor(int floor) {
        if (floor < minfloor || floor > maxfloor || doorsopen) {
            System.out.println("Cannot move to floor.");
            return;
        }

        targetfloor = floor;

        if (currentfloor < floor && direction.equals("DOWN")) {
            stop();
        } else if (currentfloor > floor && direction.equals("UP")) {
            stop();
        }

        if (currentfloor < floor) {
            while (currentfloor < floor) {
                int previousfloor = currentfloor;
                moveUp();

                if (previousfloor == currentfloor) {
                    stop();
                    targetfloor = null;
                    throw new IllegalStateException("Elevator cannot move up.");
                }
            }
        } else if (currentfloor > floor){
            while (currentfloor > floor){
                int previousfloor = currentfloor;
                moveDown();

                if (currentfloor == previousfloor) {
                    stop();
                    targetfloor = null;
                    throw new IllegalStateException("Elevator cannot move down.");
                }
            } 
        }

        stop();
        targetfloor = null;

    }
    // Εμφάνιση τρέχουσας κατάστασης ανελκυστήρα
    public void displayStatus() {
        System.out.println("Elevator ID: " + id);
        System.out.println("Current floor: " + currentfloor);
        System.out.println("Target floor: " + targetfloor);
        System.out.println("Elevator motion status: " + status);
        System.out.println("Elevator direction: " + direction);
        System.out.println("ELevator door status: " + getDoorState());
    }
}
