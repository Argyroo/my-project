package elevator;

public class Main {
    public static void main(String[] args) {
        //Ελεγχος αν δοθηκε elevator ID
        if (args.length == 0) {
            System.out.println("Please provide elevator ID");
            return;
        }

        //λαβη αναγνωριστικού από τη γραμμή εντολων
        String elevatorID = args[0];

        //ελεγχος εγκυρότητας αναγνωριστικού
        if (!elevatorID.matches("[A-Ta-t")) {
            System.out.println("Invalid elevator ID");
            return;
        }

        //μετατροπη elevatorID σε κεφαλαιο
        elevatorID = elevatorID.toUpperCase();

        //Δημιουργία αντκειμένου ανελκυστήρα
        ElevatorActions elevator = new ElevatorActions(elevatorID, 0, 0, 200);

        //εμφάνιση αρχικής κατάστασης ανελκυστήρα
        elevator.displayStatus();

        //Μόλις δημιουργηθεί κλάση ElevatorServer θα προστεθουν εντολες στην main
    }
}