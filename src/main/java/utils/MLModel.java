package utils;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.json.JSONObject;

public class MLModel {

    private static final String API_URL = "http://127.0.0.1:8000/predict-selector";

    /**
     * Predicts a CSS selector for the given element description using ML API.
     * @param pageHtml Full HTML of the page (currently not used in rule-based API)
     * @param elementDescription Description of the element (e.g., "username input", "password input", "login button")
     * @return CSS selector string (e.g., "#user-name") or empty string if not found
     */
    public static String predictSelector(String pageHtml, String elementDescription) {
        try {
            // Prepare JSON payload
            String payload = String.format("{\"html\": \"%s\", \"description\": \"%s\"}",
                    escapeJson(pageHtml), escapeJson(elementDescription));

            // Open HTTP connection
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            // Send payload
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            // Read response
            InputStream is = conn.getInputStream();
            String response;
            try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
                response = scanner.useDelimiter("\\A").next();
            }

            // Parse JSON using org.json
            JSONObject obj = new JSONObject(response);
            String selector = obj.optString("selector", "");
            System.out.println("[MLModel] Received selector: " + selector);
            return selector;

        } catch (IOException e) {
            System.out.println("[MLModel] IOException: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("[MLModel] Exception: " + e.getMessage());
            e.printStackTrace();
        }
        return "";
    }

    // Escape JSON special characters
    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "")
                .replace("\r", "");
    }
}
