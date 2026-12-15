package com.stommarket24.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AI consultant on Google Gemini's free tier (key from aistudio.google.com, GEMINI_API_KEY).
 * Free-tier limits are small and Google may use free-tier chats to improve its products; when the limit is
 * reached the controller falls back to {@link BasicConsultant}.
 */
@Service
public class GeminiConsultant {
    private static final Logger log = LoggerFactory.getLogger(GeminiConsultant.class);
    private static final String BASE = "https://generativelanguage.googleapis.com/v1beta/models/";

    private final String apiKey;
    private final String model;
    private final String baseUrl;
    private final ConsultantPrompt prompt;
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public GeminiConsultant(@Value("${app.ai.gemini-api-key:}") String apiKey,
                            @Value("${app.ai.gemini-model:gemini-2.5-flash}") String model,
                            @Value("${app.ai.gemini-base-url:" + BASE + "}") String baseUrl,
                            ConsultantPrompt prompt) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        this.baseUrl = baseUrl;
        this.prompt = prompt;
        if (enabled()) log.info("AI consultant: Gemini, model {}", model);
    }

    public boolean enabled() { return !apiKey.isEmpty(); }

    public String reply(String lang, List<AiConsultant.Turn> history) {
        if (!enabled()) throw new AiConsultant.Unavailable("ai_disabled");
        List<Map<String, Object>> contents = new ArrayList<>();
        for (AiConsultant.Turn t : history)
            contents.add(Map.of("role", "assistant".equals(t.role()) ? "model" : "user", "parts", List.of(Map.of("text", t.text()))));
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", prompt.system() + "\n\n" + ConsultantPrompt.language(lang)))),
                "contents", contents,
                "generationConfig", Map.of("maxOutputTokens", 4096));
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + URLEncoder.encode(model, StandardCharsets.UTF_8) + ":generateContent"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (res.statusCode() == 429) {
                log.info("Gemini free-tier limit reached");
                throw new AiConsultant.Unavailable("ai_busy");
            }
            if (res.statusCode() / 100 != 2) {
                log.warn("Gemini API error {}: {}", res.statusCode(), res.body().length() > 500 ? res.body().substring(0, 500) : res.body());
                throw new AiConsultant.Unavailable("ai_error");
            }
            StringBuilder text = new StringBuilder();
            for (JsonNode part : json.readTree(res.body()).path("candidates").path(0).path("content").path("parts")) {
                if (!part.path("thought").asBoolean(false)) text.append(part.path("text").asText(""));
            }
            if (text.toString().isBlank()) throw new AiConsultant.Unavailable("ai_empty");
            return text.toString().trim();
        } catch (AiConsultant.Unavailable e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiConsultant.Unavailable("ai_error");
        } catch (Exception e) {
            log.warn("Gemini call failed: {}", e.toString());
            throw new AiConsultant.Unavailable("ai_error");
        }
    }
}
