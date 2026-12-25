package controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

import exceptions.InvalidFloorException;

// Περιέχει τη λογική Destination Dispatch.
/**
 * Συντονίζει την επιλογή ανελκυστήρα και την ανάθεση διαδρομών στους
 * καταγεγραμμένους ανελκυστήρες.
 */
public class CentralService {

    private final ElevatorTracker tracker;
    private final int maxFloors;
    private final HttpClient httpClient;

    /**
     * Δημιουργεί μια νέα κεντρική υπηρεσία για τη διαχείριση αναθέσεων
     * ανελκυστήρων.
     *
     * @param tracker ο tracker που διατηρεί τις τρέχουσες θέσεις και καταστάσεις
     * @param maxFloors το μέγιστο πλήθος ορόφων του κτιρίου (πρέπει να είναι θετικό)
     * @throws NullPointerException αν το {@code tracker} είναι {@code null}
     * @throws IllegalArgumentException αν το {@code maxFloors} είναι μικρότερο ή ίσο του μηδενός
     */
    public CentralService(ElevatorTracker tracker, int maxFloors) {
        this.tracker = Objects.requireNonNull(
                tracker, "ElevatorTracker must not be null.");
        if (maxFloors <= 0) {
            throw new IllegalArgumentException(
                    "maxFloors must be greater than 0, received: " + maxFloors);
        }
        this.maxFloors = maxFloors;
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * Ελέγχει αν ο δοθείς όροφος είναι έγκυρος σύμφωνα με τον tracker.
     *
     * @param floor ο όροφος προς έλεγχο
     * @return {@code true} αν ο όροφος είναι έγκυρος, αλλιώς {@code false}
     */
    public boolean isValidFloor(int floor) {
        return tracker.isValidFloor(floor);
    }

    /**
     * Επικυρώνει ότι ο όροφος βρίσκεται εντός έγκυρων ορίων.
     *
     * @param floor ο όροφος προς έλεγχο
     * @throws InvalidFloorException αν ο όροφος δεν είναι έγκυρος
     */
    public void validateFloorInRange(int floor) throws InvalidFloorException {
        if (!isValidFloor(floor)) {
            throw new InvalidFloorException("Invalid floor: " + floor);
        }
    }

    /**
     * Υπολογίζει την απόσταση σε ορόφους μεταξύ δύο σημείων.
     *
     * @param floor1 ο πρώτος όροφος
     * @param floor2 ο δεύτερος όροφος
     * @return η απόλυτη διαφορά ορόφων
     */
    public int calculateFloorDistance(int floor1, int floor2) {
        return Math.abs(floor1 - floor2);
    }

    /**
     * Επικυρώνει τους ορόφους παραλαβής και προορισμού μιας διαδρομής.
     *
     * @param pickupFloor ο όροφος παραλαβής
     * @param destinationFloor ο όροφος προορισμού
     * @throws InvalidFloorException αν κάποιος όροφος είναι εκτός ορίων ή αν είναι ίδιοι
     */
    public void validateTrip(int pickupFloor, int destinationFloor) throws InvalidFloorException {
        validateFloorInRange(pickupFloor);
        validateFloorInRange(destinationFloor);

        if (pickupFloor == destinationFloor) {
            throw new InvalidFloorException(
                    "Pickup and destination floors must be different.");
        }
    }
    // Αλγόριθμος Destination Dispatch

    /**
     * Επιλέγει τον πλησιέστερο διαθέσιμο ανελκυστήρα για τον όροφο κλήσης.
     *
     * @param pickupFloor ο όροφος όπου περιμένει ο επιβάτης
     * @return τον επιλεγμένο {@link ElevatorTracker.ElevatorInfo} ή {@code null} αν δεν υπάρχει διαθέσιμος
     */
    public ElevatorTracker.ElevatorInfo findBestElevator(int pickupFloor) {
        return findBestElevator(pickupFloor, java.util.Set.of());
    }

    private ElevatorTracker.ElevatorInfo findBestElevator(int pickupFloor, java.util.Set<String> tried) {
        if (!isValidFloor(pickupFloor)) {
            return null;
        }

        ElevatorTracker.ElevatorInfo best = null;
        int minDistance = Integer.MAX_VALUE;

        for (ElevatorTracker.ElevatorInfo elevator : tracker.getAllElevators()) {
            if (tried.contains(elevator.getId())) continue;
            int currentFloor = elevator.getCurrentFloor();
            if (!isValidFloor(currentFloor)) {
                continue;
            }
            if (!"OK".equals(String.valueOf(elevator.getOperationalStatus()))) {
                continue;
            }

            int distance = calculateFloorDistance(currentFloor, pickupFloor);
            // TODO: Διόρθωση αλγορίθμου εύρεσης βέλτιστου ανελκυστήρα.
            //Επιλέγεται πάντα ο Α.
            if (distance < minDistance) {
                minDistance = distance;
                best = elevator;
            }
        }
        return best;
    }

    /**
     * Επικυρώνει τους ορόφους και αναθέτει διαδρομή σε ανελκυστήρα.
     *
     * @param pickupFloor ο όροφος εκκίνησης της διαδρομής
     * @param destinationFloor ο όροφος προορισμού της διαδρομής
     * @return το αναγνωριστικό του ανελκυστήρα που ανατέθηκε
     * @throws InvalidFloorException αν οι όροφοι είναι ίσοι ή εκτός έγκυρων ορίων
     */
    public String assignElevator(int pickupFloor, int destinationFloor) throws InvalidFloorException {
        return dispatch(pickupFloor, destinationFloor).id();
    }

    record Assignment(String id, int seconds) { }

    Assignment dispatch(int pickupFloor, int destinationFloor) throws InvalidFloorException {
        validateTrip(pickupFloor, destinationFloor);
        var quotes = tracker.getAllElevators().stream()
                .filter(e -> "OK".equals(e.getOperationalStatus()))
                .map(e -> quote(e, pickupFloor)).toList();
        var candidates = quotes.stream().map(f -> f.join()).filter(q -> q.seconds() >= 0)
                .sorted(java.util.Comparator.comparingInt(Quote::seconds)).toList();
        for (Quote candidate : candidates) {
            var chosen = candidate.car();
            int seconds = notifyElevatorTrip(chosen, pickupFloor, destinationFloor);
            if (seconds >= 0) return new Assignment(chosen.getId(), seconds);
        }
        throw new NoElevator();
    }

    static final class NoElevator extends RuntimeException { }
    static final class UnknownDelivery extends RuntimeException { }

    // -1 μόνο αν δεν πραγματοποιήθηκε σύνδεση.
    int notifyElevatorTrip(ElevatorTracker.ElevatorInfo elevator, int pickupFloor, int destinationFloor) {
        Objects.requireNonNull(
                elevator, "ElevatorInfo must not be null.");

        String jsonPayload = String.format(
                java.util.Locale.ROOT,
                "{\"pickupFloor\":%d,\"destinationFloor\":%d}",
                pickupFloor,
                destinationFloor);

        URI uri = URI.create(
                "http://localhost:"
                + elevator.getPort()
                + "/api/v1/elevators/"
                + elevator.getId()
                + "/destinations");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", "application/json")
                .timeout(java.time.Duration.ofSeconds(2))
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        try {
            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 && response.body().matches(
                    "\\s*\\{\\s*\"status\"\\s*:\\s*\"queued\"\\s*\\}\\s*")) {
                int seconds = response.headers().firstValue("X-Estimated-Wait-Seconds")
                        .filter(value -> value.matches("[0-9]{1,9}"))
                        .map(Integer::parseInt).orElseThrow(UnknownDelivery::new);
                return seconds;
            }
        } catch (java.net.ConnectException refused) {
            return -1;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (java.io.IOException ex) {
            System.err.println("Dispatch failed: " + ex);
        }
        // Δεν επαναλαμβάνουμε την ανάθεση όταν η παραλαβή δεν είναι βέβαιη.
        throw new UnknownDelivery();
    }

    /**
     * Επιστρέφει τον tracker των ανελκυστήρων.
     *
     * @return το αντικείμενο {@link ElevatorTracker}
     */
    public ElevatorTracker getTracker() {
        return tracker;
    }

    /**
     * Επιστρέφει το μέγιστο πλήθος ορόφων.
     *
     * @return το μέγιστο πλήθος ορόφων
     */
    public int getMaxFloors() {
        return maxFloors;
    }

    record Quote(ElevatorTracker.ElevatorInfo car, int seconds) { }

    java.util.concurrent.CompletableFuture<Quote> quote(ElevatorTracker.ElevatorInfo car, int floor) {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + car.getPort()
                + "/api/v1/elevators/" + car.getId() + "/estimate?pickup=" + floor))
                .timeout(java.time.Duration.ofSeconds(1)).GET().build();
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> new Quote(car, r.statusCode() == 200 && r.body().matches("[0-9]{1,9}")
                        ? Integer.parseInt(r.body()) : -1))
                .exceptionally(ex -> new Quote(car, -1));
    }
}
