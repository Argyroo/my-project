package evaluator;

import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MainTest {

    @Test
    void testMain_DefaultArguments() {
        // Αναχαιτίζουμε τη δημιουργία των αντικειμένων μέσα στη main
        try (MockedConstruction<EvaluatorClient> mockedClient = mockConstruction(EvaluatorClient.class);
             MockedConstruction<MetricsCollector> mockedMetrics = mockConstruction(MetricsCollector.class);
             MockedConstruction<ScenarioRunner> mockedRunner = mockConstruction(ScenarioRunner.class)) {

            // Εκτέλεση της main χωρίς ορίσματα
            Main.main(new String[]{});

            // Επιβεβαίωση ότι δημιουργήθηκε 1 instance από το καθένα
            assertEquals(1, mockedClient.constructed().size());
            assertEquals(1, mockedMetrics.constructed().size());
            assertEquals(1, mockedRunner.constructed().size());

            // Έλεγχος ότι η runScenario κλήθηκε με τις default τιμές:
            // ("MORNING_RUSH", 10, 10, 500)
            ScenarioRunner runnerInstance = mockedRunner.constructed().get(0);
            verify(runnerInstance, times(1)).runScenario("MORNING_RUSH", 10, 10, 500);
        }
    }

    @Test
    void testMain_CustomArguments() {
        // Καταγραφή του System.out για έλεγχο των μηνυμάτων στην κονσόλα
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try (MockedConstruction<EvaluatorClient> mockedClient = mockConstruction(EvaluatorClient.class);
             MockedConstruction<MetricsCollector> mockedMetrics = mockConstruction(MetricsCollector.class);
             MockedConstruction<ScenarioRunner> mockedRunner = mockConstruction(ScenarioRunner.class)) {

            // Εκτέλεση της main με custom ορίσματα
            String[] customArgs = {"RANDOM_TRAFFIC", "25", "15", "100"};
            Main.main(customArgs);

            // Έλεγχος ότι η runScenario κλήθηκε με τις custom τιμές
            ScenarioRunner runnerInstance = mockedRunner.constructed().get(0);
            verify(runnerInstance, times(1)).runScenario("RANDOM_TRAFFIC", 25, 15, 100);

            // Έλεγχος της εξόδου στην κονσόλα
            String consoleOutput = outContent.toString();
            assertTrue(consoleOutput.contains("Σενάριο: RANDOM_TRAFFIC | Κλήσεις: 25 | Όροφοι: 15"));

        } finally {
            // Επαναφορά του System.out
            System.setOut(originalOut);
        }
    }

    @Test
    void testMain_InvalidNumberArgument_ThrowsException() {
        // Έλεγχος συμπεριφοράς όταν δοθεί μη έγκυρος αριθμός (π.χ. κείμενο αντί για πλήθος κλήσεων)
        String[] invalidArgs = {"MORNING_RUSH", "not_a_number"};

        assertThrows(NumberFormatException.class, () -> Main.main(invalidArgs));
    }
}
