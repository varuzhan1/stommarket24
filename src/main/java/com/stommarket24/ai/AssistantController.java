package com.stommarket24.ai;

import com.stommarket24.web.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Public chat endpoint for the AI consultant widget. */
@RestController
@RequestMapping("/api/v1/assistant")
public class AssistantController {
    static final int MAX_TURNS = 20, MAX_CHARS = 2000;
    // Per-visitor limit, so the chat can't be used to burn through the API budget.
    static final int PER_WINDOW = 20;
    static final long WINDOW_MS = 10 * 60_000;

    public record ChatTurn(String role, String text) {}
    public record ChatRequest(String lang, List<ChatTurn> messages) {}

    private final AiConsultant ai;
    private final GeminiConsultant gemini;
    private final BasicConsultant basic;
    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public AssistantController(AiConsultant ai, GeminiConsultant gemini, BasicConsultant basic) {
        this.ai = ai; this.gemini = gemini; this.basic = basic;
    }

    private boolean aiOn() { return ai.enabled() || gemini.enabled(); }

    /** The chat is always on: "ai" with a Claude or Gemini key, otherwise "basic" (ready answers + catalog search). */
    @GetMapping
    Map<String, Object> status() { return Map.of("enabled", true, "mode", aiOn() ? "ai" : "basic"); }

    @PostMapping("/chat")
    Map<String, Object> chat(@RequestBody ChatRequest req, HttpServletRequest http) {
        if (req == null || req.messages() == null || req.messages().isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "messages_required");

        List<ChatTurn> in = req.messages();
        in = in.subList(Math.max(0, in.size() - MAX_TURNS), in.size());
        List<AiConsultant.Turn> turns = new ArrayList<>();
        for (ChatTurn t : in) {
            String text = t == null || t.text() == null ? "" : t.text().strip();
            if (text.isEmpty()) continue;
            if (text.length() > MAX_CHARS) text = text.substring(0, MAX_CHARS);
            String role = "assistant".equals(t.role()) ? "assistant" : "user";
            // The API needs alternating turns that start with the user: merge repeats, drop a leading assistant greeting.
            if (turns.isEmpty() && role.equals("assistant")) continue;
            if (!turns.isEmpty() && turns.get(turns.size() - 1).role().equals(role)) {
                AiConsultant.Turn last = turns.remove(turns.size() - 1);
                turns.add(new AiConsultant.Turn(role, last.text() + "\n\n" + text));
            } else turns.add(new AiConsultant.Turn(role, text));
        }
        if (turns.isEmpty() || !turns.get(turns.size() - 1).role().equals("user")) throw new ApiException(HttpStatus.BAD_REQUEST, "messages_required");

        String lang = req.lang() == null ? "ru" : req.lang();
        String question = turns.get(turns.size() - 1).text();
        if (!aiOn()) return Map.of("reply", basic.reply(lang, question), "mode", "basic");
        if (!allow(clientIp(http))) throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "ai_rate_limited");
        try {
            return Map.of("reply", ai.enabled() ? ai.reply(lang, turns) : gemini.reply(lang, turns), "mode", "ai");
        } catch (AiConsultant.Unavailable e) {
            // Free-tier limit or an API hiccup: the visitor still gets the ready answers and catalog search.
            return Map.of("reply", basic.reply(lang, question), "mode", "basic");
        }
    }

    private boolean allow(String key) {
        long now = System.currentTimeMillis();
        if (hits.size() > 10_000) hits.clear();
        Deque<Long> q = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > WINDOW_MS) q.pollFirst();
            if (q.size() >= PER_WINDOW) return false;
            q.addLast(now);
            return true;
        }
    }

    // Behind Caddy the real visitor address comes from X-Forwarded-For via server.forward-headers-strategy=native
    // (compose.prod.yaml), so the header itself is never trusted here.
    private static String clientIp(HttpServletRequest r) { return r.getRemoteAddr(); }
}
