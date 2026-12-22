package user;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Πελάτης REST για επικοινωνία του τερματικού με τον κεντρικό ελεγκτή. */
public class CentralClient {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private static final Pattern TOTAL_FLOORS_PATTERN =
            Pattern.compile("\"totalFloors\"\\s*:\\s*([1-9][0-9]{0,2})\\s*(?=[,}])");

    private final HttpClient httpClient;
    private final String baseUrl;

    /** Δημιουργεί πελάτη με προεπιλεγμένο URL. */
    public CentralClient() {
        this(DEFAULT_BASE_URL);
    }

    /**
     * Δημιουργεί πελάτη για συγκεκριμένο base URL.
     *
     * @param baseUrl βασικό URL κεντρικού συστήματος
     */
    public CentralClient(String baseUrl) {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(), baseUrl);
    }

    /**
     * Δημιουργεί πελάτη με ενσωματωμένο {@link HttpClient} (για δοκιμές).
     *
     * @param httpClient στιγμιότυπο {@link HttpClient}
     * @param baseUrl βασικό URL κεντρικού συστήματος
     */
    public CentralClient(HttpClient httpClient, String baseUrl) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
        String trimmed = Objects.requireNonNull(baseUrl, "baseUrl must not be null").trim();
        this.baseUrl = trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }

    /**
     * Δημιουργεί το JSON payload αιτήματος κλήσης ανελκυστήρα.
     *
     * @param installationFloor όροφος εγκατάστασης
     * @param destinationFloor όροφος προορισμού
     * @return συμβολοσειρά JSON
     */
    public String buildPayload(int installationFloor, int destinationFloor) {
        if (installationFloor < 0 || destinationFloor < 0) {
            throw new IllegalArgumentException("Οι όροφοι πρέπει να είναι >= 0.");
        }
        return String.format(
                "{\"sourceFloor\":%d,\"destinationFloor\":%d}",
                installationFloor,
                destinationFloor);
    }

    /**
     * Αποστέλλει αίτημα κλήσης ανελκυστήρα και επιστρέφει την απόκριση ή μήνυμα σφάλματος.
     *
     * @param installationFloor όροφος εγκατάστασης
     * @param destinationFloor όροφος προορισμού
     * @return απόκριση διακομιστή ή φιλικό μήνυμα σφάλματος
     */
    public String sendRequest(int installationFloor, int destinationFloor) {
        try {
            String payload = buildPayload(installationFloor, destinationFloor);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/v1/dispatch"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            }
            return "Σφάλμα διακομιστή: HTTP " + response.statusCode();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Η αποστολή του αιτήματος διακόπηκε.";
        } catch (Exception e) {
            return "Αποτυχία σύνδεσης με τον κεντρικό ελεγκτή: " + e.getMessage();
        }
    }

    /**
     * Ανακτά το συνολικό πλήθος των ορόφων του κτιρίου
     * από το Κεντρικό Σύστημα Ελέγχου μέσω REST API.
     *
     * @return το συνολικό πλήθος των ορόφων
     * @throws IOException σε περίπτωση αποτυχίας επικοινωνίας
     * @throws InterruptedException σε περίπτωση διακοπής του αιτήματος
     */
    public int getTotalFloors() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl).resolve("/api/v1/system/config"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
        }

        Matcher matcher = TOTAL_FLOORS_PATTERN.matcher(response.body());
        if (!matcher.find()) {
            throw new IOException("Λείπει ή δεν είναι έγκυρο το totalFloors.");
        }

        int count = Integer.parseInt(matcher.group(1));
        if (count < 3 || count > 200) {
            throw new IOException("Το πλήθος ορόφων πρέπει να είναι 3 έως 200.");
        }
        return count;
    }
} 
