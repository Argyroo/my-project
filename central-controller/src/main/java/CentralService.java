package controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

//Περιέχει τη λογική Destination Dispatch.
//Υπολογίζει ποιος ανελκυστήρας είναι ο βέλτιστος για κάθε κλήση.
public class CentralService {

    private final ElevatorTracker tracker;
    private final int maxFloors;
    private final HttpClient httpClient;

    public CentralService(ElevatorTracker tracker, int maxFloors) {
        this.tracker = Objects.requireNonNull(
                tracker, "ElevatorTracker must not be null.");
        if (maxFloors != tracker.getNumberOfFloors()) {
            throw new IllegalArgumentException(
                    "CentralService and ElevatorTracker must use "
                            + "the same number of floors.");
        }
        this.maxFloors = maxFloors;
        this.httpClient = HttpClient.newHttpClient();
    }

    public boolean isValidFloor(int floor) {
        return floor >= 0 && floor < maxFloors;
    }
      public void validateTrip(int pickupFloor, int destinationFloor) {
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
// Αλγόριθμος Destination Dispatch

   public ElevatorTracker.ElevatorInfo findBestElevator(int pickupFloor) {
        ElevatorTracker.ElevatorInfo best = null;
        int minDistance = Integer.MAX_VALUE;

        for (ElevatorTracker.ElevatorInfo elevator : tracker.getAllElevators()) {
            int currentFloor = elevator.getCurrentFloor();
            if (!isValidFloor(currentFloor)) { continue; }
            int distance = Math.abs(currentFloor - pickupFloor);
            if (distance < minDistance) {
                minDistance = distance;
                best = elevator;
            }
        }
        return best;
    }
    public String assignElevator(int pickupFloor, int destinationFloor) {
        validateTrip(pickupFloor, destinationFloor);
        ElevatorTracker.ElevatorInfo chosen = findBestElevator(pickupFloor);
        if (chosen == null) {
            throw new IllegalStateException("No elevator with a valid recorded position was found.");
        }
        notifyElevatorStop(chosen, destinationFloor);
        System.out.println("ΑΝΑΘΕΣΗ ΚΛΗΣΗΣ (ΟΡΟΦΟΣ " + pickupFloor + " -> " + destinationFloor + ") ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ: " + chosen.getId());
        return chosen.getId();
    }

    public void notifyElevatorStop(ElevatorTracker.ElevatorInfo elevator, int destinationFloor) {
        try {
            String jsonPayload = String.format("{\"stopFloor\": %d}", destinationFloor);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:" + elevator.getPort() + "/api/v1/elevators/" + elevator.getId() + "/destinations"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {
            System.err.println("Αδυναμία αποστολής αιτήματος στον ανελκυστήρα " + elevator.getId() + " στη θύρα " + elevator.getPort());
        }
    }
    public ElevatorTracker getTracker() { return tracker; }
    public int getMaxFloors() { return maxFloors; }
}
