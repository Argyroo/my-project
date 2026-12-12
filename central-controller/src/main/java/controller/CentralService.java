package controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import exceptions.InvalidFloorException;

/**
 * Συντονίζει την επιλογή ανελκυστήρα, τον έλεγχο εγκυρότητας διαδρομών και την
 * αποστολή εντολών στάσης στους ανελκυστήρες που παρακολουθούνται.
 */
public class CentralService {

    private final ElevatorTracker tracker;
    private final HttpClient httpClient;

    /**
     * Δημιουργεί μια νέα κεντρική υπηρεσία διαχείρισης αναθέσεων ανελκυστήρων.
     *
     * @param tracker ο tracker που διατηρεί τις τρέχουσες θέσεις και την κατάσταση των ανελκυστήρων
     * @throws NullPointerException αν το {@code tracker} είναι {@code null}
     */
    public CentralService(ElevatorTracker tracker) {
        this.tracker = Objects.requireNonNull(
                tracker, "ElevatorTracker must not be null.");
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * Ελέγχει αν ο δοθείς όροφος είναι έγκυρος σύμφωνα με τον {@link ElevatorTracker}.
     *
     * @param floor ο αριθμός ορόφου προς έλεγχο
     * @return {@code true} αν ο όροφος είναι έγκυρος, διαφορετικά {@code false}
     */
    public boolean isValidFloor(int floor) {
        return tracker.isValidFloor(floor);
    }

    /**
     * Ελέγχει ότι ο όροφος παραλαβής και ο όροφος προορισμού είναι έγκυροι και διαφορετικοί.
     *
     * @param pickupFloor      ο όροφος παραλαβής (αφετηρία διαδρομής)
     * @param destinationFloor ο όροφος προορισμού
     * @throws InvalidFloorException αν κάποιος όροφος είναι μη έγκυρος ή αν οι δύο όροφοι είναι ίδιοι
     */
    public void validateTrip(int pickupFloor, int destinationFloor) throws InvalidFloorException {
        if (!isValidFloor(pickupFloor)) {
            throw new InvalidFloorException("Invalid pickup floor: " + pickupFloor);
        }
        if (!isValidFloor(destinationFloor)) {
            throw new InvalidFloorException("Invalid destination floor: " + destinationFloor);
        }
        if (pickupFloor == destinationFloor) {
            throw new InvalidFloorException("Pickup and destination floors must be different.");
        }
    }

    /**
     * Επιλέγει τον ανελκυστήρα με έγκυρο καταγεγραμμένο όροφο που βρίσκεται πιο κοντά
     * στον {@code pickupFloor}, κρίνοντας αποκλειστικά βάσει απόστασης ορόφων.
     * Η μέθοδος δεν ελέγχει διαθεσιμότητα ή κατάσταση λειτουργίας ανελκυστήρα.
     *
     * @param pickupFloor ο όροφος στον οποίο περιμένει ο επιβάτης
     * @return το πλησιέστερο {@link ElevatorTracker.ElevatorInfo} με έγκυρο όροφο,
     *         ή {@code null} αν κανένας ανελκυστήρας δεν έχει έγκυρο όροφο
     * @throws InvalidFloorException αν ο {@code pickupFloor} δεν είναι έγκυρος όροφος
     */
    public ElevatorTracker.ElevatorInfo findBestElevator(int pickupFloor) throws InvalidFloorException {
        if (!isValidFloor(pickupFloor)) {
            throw new InvalidFloorException("Invalid pickup floor: " + pickupFloor);
        }

        ElevatorTracker.ElevatorInfo best = null;
        int minDistance = Integer.MAX_VALUE;

        for (ElevatorTracker.ElevatorInfo elevator : tracker.getAllElevators()) {
            int currentFloor = elevator.getCurrentFloor();
            if (!isValidFloor(currentFloor)) {
                continue;
            }
            int distance = Math.abs(currentFloor - pickupFloor);
            if (distance < minDistance) {
                minDistance = distance;
                best = elevator;
            }
        }
        return best;
    }

    /**
     * Επικυρώνει τους ορόφους, επιλέγει τον πλησιέστερο ανελκυστήρα και στέλνει
     * ασύγχρονα τις ειδοποιήσεις στάσης.
     *
     * @param pickupFloor      ο όροφος παραλαβής (αφετηρία διαδρομής)
     * @param destinationFloor ο όροφος προορισμού
     * @return το αναγνωριστικό του ανελκυστήρα που ανατέθηκε
     * @throws InvalidFloorException αν οι όροφοι είναι ίδιοι ή εκτός έγκυρων ορίων
     * @throws IllegalStateException αν δεν βρεθεί ανελκυστήρας με έγκυρη θέση
     */
    public String assignElevator(int pickupFloor, int destinationFloor) throws InvalidFloorException {
        return assignElevatorWithResult(pickupFloor, destinationFloor).elevatorId();
    }

    /**
     * Επικυρώνει τους ορόφους, επιλέγει τον πλησιέστερο ανελκυστήρα, στέλνει
     * ασύγχρονα τις ειδοποιήσεις στάσης και επιστρέφει τόσο το ID του ανελκυστήρα
     * όσο και το {@link CompletableFuture} με την κατάσταση παράδοσης όλων των στάσεων.
     *
     * @param pickupFloor      ο όροφος παραλαβής (αφετηρία διαδρομής)
     * @param destinationFloor ο όροφος προορισμού
     * @return ένα {@link AssignmentResult} με το ID του ανελκυστήρα και την κατάσταση ολοκλήρωσης
     * @throws InvalidFloorException αν οι όροφοι είναι ίδιοι ή εκτός έγκυρων ορίων
     * @throws IllegalStateException αν δεν βρεθεί ανελκυστήρας με έγκυρη θέση
     */
    public AssignmentResult assignElevatorWithResult(int pickupFloor, int destinationFloor)
            throws InvalidFloorException {
        validateTrip(pickupFloor, destinationFloor);
        ElevatorTracker.ElevatorInfo chosen = findBestElevator(pickupFloor);
        if (chosen == null) {
            throw new IllegalStateException("No elevator with a valid recorded position was found.");
        }

        // Αν δεν είναι ήδη στον όροφο κλήσης, ειδοποιείται πρώτα για παραλαβή.
        CompletableFuture<Boolean> pickupFuture = chosen.getCurrentFloor() != pickupFloor
                ? notifyElevatorStop(chosen, pickupFloor)
                : CompletableFuture.completedFuture(true);
        CompletableFuture<Boolean> destinationFuture = notifyElevatorStop(chosen, destinationFloor);

        CompletableFuture<Boolean> allDelivered = pickupFuture.thenCombine(
                destinationFuture, (pickupOk, destOk) -> pickupOk && destOk);

        System.out.println("ΑΝΑΘΕΣΗ ΚΛΗΣΗΣ (ΟΡΟΦΟΣ " + pickupFloor + " -> " + destinationFloor
                + ") ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ: " + chosen.getId());
        return new AssignmentResult(chosen.getId(), allDelivered);
    }

    /**
     * Αποστέλλει ασύγχρονα αίτημα προσθήκης στάσης στον συγκεκριμένο ανελκυστήρα.
     * Η αποστολή γίνεται μέσω HTTP με προσέγγιση best-effort: σφάλματα δικτύου ή
     * αποκρίσεις εκτός 2xx καταγράφονται στο {@code System.err} και επιστρέφουν {@code false}
     * χωρίς να ρίχνουν εξαίρεση από το επιστρεφόμενο future.
     *
     * @param elevator  ο ανελκυστήρας στόχος
     * @param stopFloor ο όροφος στάσης
     * @return ένα {@link CompletableFuture} που ολοκληρώνεται με {@code true} μόνο σε απόκριση 2xx,
     *         ή {@code false} σε αποτυχία
     */
    public CompletableFuture<Boolean> notifyElevatorStop(ElevatorTracker.ElevatorInfo elevator, int stopFloor) {
        Objects.requireNonNull(elevator, "ElevatorInfo must not be null.");

        String jsonPayload = String.format("{\"stopFloor\": %d}", stopFloor);
        URI uri = URI.create("http://localhost:" + elevator.getPort()
                + "/api/v1/elevators/" + elevator.getId() + "/destinations");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .handle((response, ex) -> {
                    if (ex != null) {
                        System.err.println("Αδυναμία αποστολής αιτήματος στον ανελκυστήρα "
                                + elevator.getId() + " στη θύρα " + elevator.getPort() + ": " + ex.getMessage());
                        return false;
                    }
                    int status = response.statusCode();
                    if (status < 200 || status >= 300) {
                        System.err.println("Μη επιτυχής απόκριση (" + status
                                + ") από τον ανελκυστήρα " + elevator.getId());
                        return false;
                    }
                    return true;
                });
    }

    /**
     * Επιστρέφει το αντικείμενο {@link ElevatorTracker} που χρησιμοποιεί η υπηρεσία.
     *
     * @return το στιγμιότυπο του {@link ElevatorTracker}
     */
    public ElevatorTracker getTracker() {
        return tracker;
    }

    /**
     * Αναπαριστά το αποτέλεσμα ανάθεσης ανελκυστήρα μαζί με την ασύγχρονη κατάσταση παράδοσης στάσεων.
     *
     * @param elevatorId        το αναγνωριστικό του επιλεγμένου ανελκυστήρα
     * @param allStopsDelivered future που επιστρέφει {@code true} αν όλες οι στάσεις έλαβαν απόκριση 2xx
     */
    public record AssignmentResult(String elevatorId, CompletableFuture<Boolean> allStopsDelivered) {
    }
}