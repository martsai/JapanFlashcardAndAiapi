package service;

import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class GeminiApiService {

    // !!! API Key !!!
    private static final String API_KEY = "AIzaSyDXDJOO33O6EX67vKt9TusOSLwt9fTU-SM";

    // **จุดที่แก้ไข:** เปลี่ยนชื่อโมเดลเป็น gemini-2.0-flash
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

    private final HttpClient client = HttpClient.newHttpClient();

    public CompletableFuture<String> generateExampleSentence(String word) {
        String prompt = "Create a simple Japanese example sentence using the word '" + word + "'. "
                + "Provide the sentence, its reading in hiragana, and a Thai translation. "
                + "Format the response as: Sentence [Reading] - Translation";

        String requestBody = new JSONObject()
                .put("contents", new JSONObject[]{
                        new JSONObject().put("parts", new JSONObject[]{
                                new JSONObject().put("text", prompt)
                        })
                })
                .toString();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(this::parseResponse);
    }

    private String parseResponse(HttpResponse<String> response) {
        if (response.statusCode() == 200) {
            try {
                JSONObject jsonResponse = new JSONObject(response.body());
                return jsonResponse.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");
            } catch (Exception e) {
                e.printStackTrace();
                return "Error: ไม่สามารถอ่านผลลัพธ์จาก API ได้";
            }
        } else {
            System.err.println("Gemini API Error: " + response.body());
            return "Error: " + response.statusCode() + " ไม่สามารถเชื่อมต่อ API ได้";
        }
    }
}
