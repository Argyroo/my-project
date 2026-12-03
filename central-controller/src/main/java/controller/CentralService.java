package controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

import exceptions.InvalidFloorException;

//Περιέχει τη λογική Destination Dispatch.
/**
 * Coordinates elevator selection and trip assignment across tracked elevators.
 */
public class CentralService {

    private final ElevatorTracker tracker;
    private final int maxFloors;
    private final HttpClient httpClient;

/**
     * Creates a new central service for managing elevator assignments.
     *
     * @param tracker   tracker maintaining current elevator positions and state
     * @param maxFloors total number of floors in the building (must be positive)
     * @throws NullPointerException     if {@code tracker} is {@code null}
     * @throws IllegalArgumentException if {@code maxFloors} is less than or equal to zero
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

    public boolean isValidFloor(int floor) {
        return tracker.isValidFloor(floor);
    }
      public void validateTrip(int pickupFloor, int destinationFloor) throws InvalidFloorException {
        if (!isValidFloor(pickupFloor)) {
            throw new InvalidFloorException(
                    "Invalid pickup floor: " + pickupFloor);
        }
        if (!isValidFloor(destinationFloor)) {
            throw new InvalidFloorException(
                    "Invalid destination floor: " + destinationFloor);
        }
        if (pickupFloor == destinationFloor) {
            throw new InvalidFloorException(
                    "Pickup and destination floors must be different.");
        }
    }
// Αλγόριθμος Destination Dispatch

/**
     * Selects the closest available elevator to the requested pickup floor.
     *
     * @param pickupFloor floor where the passenger is waiting
     * @return the chosen {@link ElevatorTracker.ElevatorInfo}, or {@code null} if none is available
     */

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

    /**
     * Validates pickup and destination floors and assigns an elevator for the trip.
     *
     * @param fromFloor starting floor of the trip
     * @param toFloor   destination floor of the trip
     * @return the identifier of the assigned elevator
     * @throws InvalidFloorException if the floors are equal or outside valid bounds
     */
    
    public String assignElevator(int pickupFloor, int destinationFloor) throws InvalidFloorException {
        validateTrip(pickupFloor, destinationFloor);
        ElevatorTracker.ElevatorInfo chosen = findBestElevator(pickupFloor);
        if (chosen == null) {
            throw new IllegalStateException("No elevator with a valid recorded position was found.");
        }
        // Αν δεν είναι ήδη στον όροφο κλήσης, πηγαίνει πρώτα εκεί για παραλαβή
        if (chosen.getCurrentFloor() != pickupFloor) {
            notifyElevatorStop(chosen, pickupFloor);
        }
        // Μετά προσθέτει και τον τελικό προορισμό
        notifyElevatorStop(chosen, destinationFloor);
        System.out.println("ΑΝΑΘΕΣΗ ΚΛΗΣΗΣ (ΟΡΟΦΟΣ " + pickupFloor + " -> " + destinationFloor + ") ΣΤΟΝ ΑΝΕΛΚΥΣΤΗΡΑ: " + chosen.getId());
        return chosen.getId();
    }

public void notifyElevatorStop(ElevatorTracker.ElevatorInfo elevator, int stopFloor) {
    String jsonPayload = String.format("{\"stopFloor\": %d}", stopFloor);
    URI uri = URI.create("http://localhost:" + elevator.getPort() + "/api/v1/elevators/" + elevator.getId() + "/destinations");

    HttpRequest request = HttpRequest.newBuilder()
            .uri(uri)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build();

    httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding())
            .thenAccept(response -> {
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    System.err.println("Μη επιτυχής απόκριση (" + response.statusCode()
                            + ") από τον ανελκυστήρα " + elevator.getId());
                }
            })
            .exceptionally(ex -> {
                System.err.println("Αδυναμία αποστολής αιτήματος στον ανελκυστήρα " + elevator.getId()
                        + " στη θύρα " + elevator.getPort() + ": " + ex.getMessage());
                return null;
            });
}
    public ElevatorTracker getTracker() { return tracker; }
    public int getMaxFloors() { return maxFloors; }
    private int calculateFloorDistance(int currentFloor, int targetFloor) {
        return Math.abs(currentFloor - targetFloor);
    }

    private void validateFloorInRange(int floor, String label) throws InvalidFloorException {
        if (floor < 0 || floor >= maxFloors) {
            throw new InvalidFloorException(
                    label + " floor " + floor + " is out of bounds [0, " + (maxFloors - 1) + "]");
        }
    }
}
