import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class Currencyconverter {

    // Get your free API key by signing up at https://exchangerate-api.com
    private static final String API_KEY = "YOUR_API_KEY_HERE";

    public static Double getExchangeRate(String baseCurrency, String targetCurrency) {
        // Construct the correct v6 endpoint URL
        String urlStr = "https://exchangerate-api.com" + API_KEY + "/latest/" + baseCurrency;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlStr))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String responseBody = response.body();

                // Simple JSON parsing logic to avoid third-party library dependencies (like Jackson or Gson)
                if (responseBody.contains("\"result\":\"success\"")) {
                    // Locate the target currency rate inside the JSON string
                    String searchKey = "\"" + targetCurrency + "\":";
                    if (responseBody.contains(searchKey)) {
                        int index = responseBody.indexOf(searchKey) + searchKey.length();
                        int endIndex = responseBody.indexOf(",", index);
                        if (endIndex == -1 || endIndex > responseBody.indexOf("}", index)) {
                            endIndex = responseBody.indexOf("}", index);
                        }
                        String rateStr = responseBody.substring(index, endIndex).trim();
                        return Double.parseDouble(rateStr);
                    } else {
                        System.out.println("Error: Target currency '" + targetCurrency + "' not found.");
                        return null;
                    }
                } else {
                    System.out.println("API Error: Unable to fetch data.");
                    return null;
                }
            } else {
                System.out.println("Network Error: HTTP status code " + response.statusCode());
                return null;
            }

        } catch (IOException | InterruptedException e) {
            System.out.println("Network Error: " + e.getMessage());
            Thread.currentThread().interrupt(); // Restore interrupted status
            return null;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("--- Real-Time Currency Converter ---");

        // 1. Currency Selection
        System.out.print("Enter the base currency (e.g., USD, EUR, GBP): ");
        String baseCurr = scanner.nextLine().strip().toUpperCase();

        System.out.print("Enter the target currency (e.g., INR, JPY, CAD): ");
        String targetCurr = scanner.nextLine().strip().toUpperCase();

        // 2. Amount Input & Validation
        double amount;
        System.out.print("Enter the amount in " + baseCurr + ": ");
        try {
            amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("Error: Amount must be greater than zero.");
                scanner.close();
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid numerical amount.");
            scanner.close();
            return;
        }

        System.out.println("\nFetching real-time exchange rates...");
        Double rate = getExchangeRate(baseCurr, targetCurr);

        // 3. Currency Conversion & Display Result
        if (rate != null) {
            double convertedAmount = amount * rate;
            System.out.println("----------------------------------------");
            System.out.printf("%,.2f %s = %,.2f %s%n", amount, baseCurr, convertedAmount, targetCurr);
            System.out.printf("Current Exchange Rate: 1 %s = %.4f %s%n", baseCurr, rate, targetCurr);
            System.out.println("----------------------------------------");
        }

        scanner.close();
    }
}
