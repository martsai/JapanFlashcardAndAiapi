package service;

import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class AiConversationService {

    // !!! สำคัญ: ให้ใส่ API Key ของคุณที่นี่ !!!
    private static final String API_KEY = "AIzaSyC7eq23JD9FmRWh9GRyJigDWvmkWF4pVRY";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

    private final HttpClient client = HttpClient.newHttpClient();

    public CompletableFuture<String> getAiResponse(String userInput) {
        // **จุดที่แก้ไข (1):** ปรับปรุง Prompt ให้ขอคำแปลภาษาไทยด้วย
        String prompt = "You are a friendly Japanese language tutor. The user will provide a sentence in Japanese. "
                + "Your task is to analyze it. "
                + "If the user's sentence is correct, continue the conversation naturally. "
                + "If it's incorrect, provide a correction and a brief explanation in Thai. "
                + "Also, provide a Thai translation for your Japanese conversational reply. "
                + "Your response MUST be in a structured JSON format as follows: "
                + "For a correct sentence: {\"is_correct\": true, \"response\": \"Your conversational reply in Japanese.\", \"translation\": \"Your Thai translation.\"} "
                + "For an incorrect sentence: {\"is_correct\": false, \"correction\": \"The correct sentence.\", \"explanation\": \"Brief explanation in Thai.\", \"response\": \"A follow-up conversational reply.\", \"translation\": \"Your Thai translation.\"}";

        String requestBody = new JSONObject()
                .put("contents", new JSONObject[]{
                        new JSONObject().put("parts", new JSONObject[]{
                                new JSONObject().put("text", prompt + "\nUser's sentence: \"" + userInput + "\"")
                        })
                })
                .toString();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }
}
