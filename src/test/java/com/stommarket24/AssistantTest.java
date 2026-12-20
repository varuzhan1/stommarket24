package com.stommarket24;

import com.stommarket24.ai.AiConsultant;
import com.stommarket24.ai.BasicConsultant;
import com.stommarket24.ai.CatalogDigest;
import com.stommarket24.ai.GeminiConsultant;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** AI consultant endpoint: on/off status, request clean-up before the Claude call, catalog text for the prompt. */
@SpringBootTest
@ActiveProfiles("autotest")
@AutoConfigureMockMvc
class AssistantTest {
    @Autowired MockMvc mvc;
    @Autowired CatalogDigest digest;
    @Autowired BasicConsultant basic;
    @MockitoBean AiConsultant ai;
    @MockitoBean GeminiConsultant gemini;

    private static org.springframework.test.web.servlet.request.RequestPostProcessor ip(String addr) {
        return r -> { r.setRemoteAddr(addr); return r; };
    }

    @Test
    @SuppressWarnings("unchecked")
    void chatSendsCleanAlternatingHistoryInTheSiteLanguage() throws Exception {
        when(ai.enabled()).thenReturn(true);
        when(ai.reply(anyString(), anyList())).thenReturn("Барев!");
        mvc.perform(get("/api/v1/assistant")).andExpect(status().isOk()).andExpect(jsonPath("$.mode").value("ai"));

        mvc.perform(post("/api/v1/assistant/chat").with(ip("10.0.0.1")).contentType(MediaType.APPLICATION_JSON).content("""
                {"lang":"hy","messages":[{"role":"assistant","text":"greeting"},{"role":"user","text":"a"},{"role":"user","text":"b"},
                 {"role":"assistant","text":"c"},{"role":"user","text":"  d  "},{"role":"user","text":""}]}"""))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reply").value("Барев!"));

        ArgumentCaptor<List<AiConsultant.Turn>> turns = ArgumentCaptor.forClass(List.class);
        verify(ai).reply(eq("hy"), turns.capture());
        assertEquals(List.of(new AiConsultant.Turn("user", "a\n\nb"), new AiConsultant.Turn("assistant", "c"), new AiConsultant.Turn("user", "d")),
                turns.getValue());
    }

    @Test
    void withoutKeysAnswersFromReadyTextsAndCatalog() throws Exception {
        mvc.perform(get("/api/v1/assistant")).andExpect(jsonPath("$.enabled").value(true)).andExpect(jsonPath("$.mode").value("basic"));
        mvc.perform(post("/api/v1/assistant/chat").contentType(MediaType.APPLICATION_JSON).content("""
                {"lang":"ru","messages":[{"role":"user","text":"Сколько стоит доставка?"}]}"""))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mode").value("basic"))
                .andExpect(jsonPath("$.reply").value(org.hamcrest.Matchers.containsString("/delivery.html")));
        verify(ai, never()).reply(anyString(), anyList());
        mvc.perform(post("/api/v1/assistant/chat").with(ip("10.0.0.2")).contentType(MediaType.APPLICATION_JSON).content("{\"lang\":\"ru\",\"messages\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void basicModeFindsProductsInEveryLanguage() {
        assertTrue(basic.reply("ru", "Какие у вас композиты?").contains("/product.html?slug="));
        assertTrue(basic.reply("en", "do you have composites").contains("/product.html?slug="));
        assertTrue(basic.reply("hy", "Kerr").contains("/product.html?slug="));
        assertTrue(basic.reply("ka", "როგორ გადავიხადო?").contains("ნაღდი"));
        assertTrue(basic.reply("ru", "абвгд").contains("/#callback"));
    }

    @Test
    void geminiLimitFallsBackToBasicAnswers() throws Exception {
        when(gemini.enabled()).thenReturn(true);
        when(gemini.reply(anyString(), anyList())).thenThrow(new AiConsultant.Unavailable("ai_busy"));
        mvc.perform(post("/api/v1/assistant/chat").with(ip("10.0.0.4")).contentType(MediaType.APPLICATION_JSON).content("""
                {"lang":"en","messages":[{"role":"user","text":"How do I pay?"}]}"""))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mode").value("basic"))
                .andExpect(jsonPath("$.reply").value(org.hamcrest.Matchers.containsString("cash")));
    }

    @Test
    void rateLimitsOneVisitor() throws Exception {
        when(ai.enabled()).thenReturn(true);
        when(ai.reply(anyString(), anyList())).thenReturn("ok");
        String body = "{\"lang\":\"ru\",\"messages\":[{\"role\":\"user\",\"text\":\"hi\"}]}";
        for (int i = 0; i < 20; i++)
            mvc.perform(post("/api/v1/assistant/chat").with(ip("10.0.0.3")).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/assistant/chat").with(ip("10.0.0.3")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void catalogTextListsProductsWithLinks() {
        String text = digest.text();
        assertTrue(text.contains("link: /product.html?slug="), text);
        assertTrue(text.contains("price: "));
    }
}
