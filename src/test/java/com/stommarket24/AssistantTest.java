package com.stommarket24;

import com.stommarket24.ai.AiConsultant;
import com.stommarket24.ai.CatalogDigest;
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
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AssistantTest {
    @Autowired MockMvc mvc;
    @Autowired CatalogDigest digest;
    @MockitoBean AiConsultant ai;

    private static org.springframework.test.web.servlet.request.RequestPostProcessor ip(String addr) {
        return r -> { r.setRemoteAddr(addr); return r; };
    }

    @Test
    @SuppressWarnings("unchecked")
    void chatSendsCleanAlternatingHistoryInTheSiteLanguage() throws Exception {
        when(ai.enabled()).thenReturn(true);
        when(ai.reply(anyString(), anyList())).thenReturn("Барев!");
        mvc.perform(get("/api/v1/assistant")).andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(true));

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
    void offWithoutKeyAndRejectsEmptyChats() throws Exception {
        when(ai.enabled()).thenReturn(false);
        mvc.perform(get("/api/v1/assistant")).andExpect(jsonPath("$.enabled").value(false));
        mvc.perform(post("/api/v1/assistant/chat").contentType(MediaType.APPLICATION_JSON).content("{\"lang\":\"ru\",\"messages\":[{\"role\":\"user\",\"text\":\"hi\"}]}"))
                .andExpect(status().isServiceUnavailable());

        when(ai.enabled()).thenReturn(true);
        mvc.perform(post("/api/v1/assistant/chat").with(ip("10.0.0.2")).contentType(MediaType.APPLICATION_JSON).content("{\"lang\":\"ru\",\"messages\":[]}"))
                .andExpect(status().isBadRequest());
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
