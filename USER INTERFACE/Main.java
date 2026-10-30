package client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Σφάλμα! Χρήση: java client.Main <όροφος_εγκατάστασης>");
            return;
        }

        int installationFloor = Integer.parseInt(args[0]);
        System.out.println("ΤΕΡΜΑΤΙΚΟ ΧΡΗΣΤΗ - ΟΡΟΦΟΣ: " + installationFloor);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Εισάγετε τον όροφο προορισμού σας: ");
        int destinationFloor = scanner.nextInt();

    }
}
