package org.example.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.Enums.IntentType;
import org.example.Enums.Sentiment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class IntentClassificationService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public IntentClassificationService(
            @Value("${mercury.api-url}") String apiUrl,
            @Value("${mercury.api-key}") String apiKey,
            @Value("${mercury.model}") String model,
            ObjectMapper objectMapper) {

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader(
                        "Authorization",
                        "Bearer " + apiKey
                )
                .build();

        this.objectMapper = objectMapper;
        this.model = model;
    }
    public IntentType classifyQuery(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty"
            );
        }
        Map<String, Object> criteria = Map.of(

                "JOURNAL_ANALYSIS",

                "Questions about the user's past emotions, "
                        + "experiences, moods, or journal entries.",

                "JOURNAL_ASSISTANT",
                "Expressing current feelings, emotional support, "
                        + "self-reflection, exploring thoughts, "
                        + "or help expressing unspoken emotions.",
                "GENERAL",
                "General conversation, greetings, coding "
                        + "questions, or unrelated topics."
        );
        Map<String, Object> question = Map.of(
                "type", "choice",
                "instructions",
                "Classify the user's primary intent. "
                        + "Choose exactly one category.",
                "criteria", criteria
        );
        Map<String, Object> request = Map.of(
                "model", model,
                "state",
                "User message: " + message,
                "questions",
                Map.of("team", question)
        );
        try {
            String response = restClient.post()
                    .uri("/api/alpha/decisions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(response);
            String choice = root.path("answers")
                    .path("team")
                    .path("choice")
                    .asText("");
            if (choice.isBlank()) {
                throw new IllegalStateException(
                        "AI returned an empty intent"
                );
            }
            return IntentType.valueOf(choice);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Intent classification failed",
                    e
            );
        }
    }

    public Sentiment classifyMood(String content) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Journal content cannot be empty"
            );
        }
        Map<String, String> criteria = Map.ofEntries(
                Map.entry("HAPPY", "The user expresses happiness, joy or satisfaction."),
                Map.entry("SAD", "The user expresses sadness, grief or disappointment."),
                Map.entry("ANGRY", "The user expresses anger, frustration or irritation."),
                Map.entry("ANXIOUS", "The user expresses worry, fear or uncertainty."),
                Map.entry("CALM", "The user expresses peace, relaxation or emotional balance."),
                Map.entry("GRATEFUL", "The user expresses thankfulness or appreciation."),
                Map.entry("HOPEFUL", "The user expresses optimism or positive expectations about the future."),
                Map.entry("EXCITED", "The user expresses enthusiasm, eagerness or anticipation."),
                Map.entry("STRESSED", "The user expresses pressure, overwhelm or mental exhaustion."),
                Map.entry("LONELY", "The user expresses isolation or feeling disconnected from others."),
                Map.entry("NEUTRAL", "The user expresses no clear dominant emotional state.")
        );
        Map<String, Object> question = Map.of(
                "type", "choice",
                "instructions",
                "Analyze the overall emotional meaning of the journal entry. "
                        + "Identify the dominant emotion and choose exactly "
                        + "one sentiment. Do not rely only on keywords. "
                        + "Choose NEUTRAL if no clear emotion is expressed.",
                "criteria", criteria
        );

        Map<String, Object> request = Map.of(
                "model", model,
                "state", "Journal entry: " + content,
                "questions", Map.of("mood", question)
        );

        try {
            String response = restClient.post()
                    .uri("/api/alpha/decisions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(response);
            String mood = root.path("answers")
                    .path("mood")
                    .path("choice")
                    .asText("");
            if (mood.isBlank()) {
                throw new IllegalStateException(
                        "AI returned an empty sentiment"
                );
            }
            return Sentiment.valueOf(
                    mood.trim().toUpperCase()
            );
        } catch (Exception e) {
            throw new RuntimeException(
                    "Mood classification failed",
                    e
            );
        }
    }

}