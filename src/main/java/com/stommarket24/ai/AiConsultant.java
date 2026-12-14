package com.stommarket24.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.RateLimitException;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaCacheControlEphemeral;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.BetaTextBlockParam;
import com.anthropic.models.beta.messages.MessageCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * AI consultant for the shop, backed by the Claude API. The API key lives only on the server
 * (ANTHROPIC_API_KEY); the browser talks to /api/v1/assistant/chat. Without a key the feature is off
 * and the chat button is not shown on the site.
 */
@Service
public class AiConsultant {
    private static final Logger log = LoggerFactory.getLogger(AiConsultant.class);

    public record Turn(String role, String text) {}

    public static class Unavailable extends RuntimeException {
        public Unavailable(String code) { super(code); }
    }

    private final AnthropicClient client;
    private final String model;
    private final ConsultantPrompt prompt;

    public AiConsultant(@Value("${app.ai.api-key:}") String apiKey,
                        @Value("${app.ai.model:claude-opus-5-5}") String model,
                        ConsultantPrompt prompt) {
        this.client = apiKey == null || apiKey.isBlank() ? null
                : AnthropicOkHttpClient.builder().fromEnv().apiKey(apiKey.trim()).timeout(Duration.ofSeconds(90)).maxRetries(2).build();
        this.model = model;
        this.prompt = prompt;
        if (client != null) log.info("AI consultant: Claude, model {}", model);
    }

    public boolean enabled() { return client != null; }

    public String reply(String lang, List<Turn> history) {
        if (client == null) throw new Unavailable("ai_disabled");

        MessageCreateParams.Builder b = MessageCreateParams.builder()
                .model(model)
                .maxTokens(4000L)
                // Short chat answers: low effort keeps replies fast and cheap.
                .outputConfig(BetaOutputConfig.builder().effort(BetaOutputConfig.Effort.LOW).build())
                // If a safety check declines a request, the API retries it on a fallback model instead of failing.
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .fallbacksDefault()
                .systemOfBetaTextBlockParams(List.of(
                        // Stable part (instructions + catalog) is cached; the language line changes per visitor, so it goes after.
                        BetaTextBlockParam.builder().text(prompt.system())
                                .cacheControl(BetaCacheControlEphemeral.builder().build()).build(),
                        BetaTextBlockParam.builder().text(ConsultantPrompt.language(lang)).build()));
        for (Turn t : history) {
            if ("assistant".equals(t.role())) b.addAssistantMessage(t.text()); else b.addUserMessage(t.text());
        }

        try {
            BetaMessage msg = client.beta().messages().create(b.build());
            if (msg.stopReason().map(r -> r.equals(BetaStopReason.REFUSAL)).orElse(false)) throw new Unavailable("ai_refused");
            String text = msg.content().stream().flatMap(c -> c.text().stream()).map(t -> t.text())
                    .reduce("", (a, c) -> a + c).trim();
            if (text.isEmpty()) throw new Unavailable("ai_empty");
            return text;
        } catch (RateLimitException e) {
            log.warn("AI consultant rate limited: {}", e.getMessage());
            throw new Unavailable("ai_busy");
        } catch (AnthropicServiceException e) {
            log.warn("AI consultant API error {}: {}", e.statusCode(), e.getMessage());
            throw new Unavailable("ai_error");
        } catch (RuntimeException e) {
            if (e instanceof Unavailable) throw e;
            log.warn("AI consultant failed: {}", e.toString());
            throw new Unavailable("ai_error");
        }
    }

}
