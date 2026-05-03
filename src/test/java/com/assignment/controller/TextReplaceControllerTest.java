package com.assignment.controller;

import com.assignment.service.TextReplaceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for {@link TextReplaceController} using {@link WebMvcTest}.
 *
 * <p>The service layer is mocked to isolate controller behaviour.
 */
@WebMvcTest(TextReplaceController.class)
class TextReplaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TextReplaceService textReplaceService;

    @Test
    @DisplayName("GET /replace?text=abc → service returns '*b$' → 200 with body '*b$'")
    void replace_delegatesToService_returnsTransformedText() throws Exception {
        when(textReplaceService.replace("abc")).thenReturn(ResponseEntity.ok("*b$"));

        mockMvc.perform(get("/replace").param("text", "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string("*b$"));
    }

    @Test
    @DisplayName("GET /replace?text=a → service returns 400 → 400 forwarded")
    void replace_shortText_returns400() throws Exception {
        when(textReplaceService.replace("a")).thenReturn(ResponseEntity.badRequest().build());

        mockMvc.perform(get("/replace").param("text", "a"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /replace?text=hi → service returns 200 empty → 200 with empty body")
    void replace_twoCharText_returns200Empty() throws Exception {
        when(textReplaceService.replace("hi")).thenReturn(ResponseEntity.ok(""));

        mockMvc.perform(get("/replace").param("text", "hi"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("GET /replace without text param → 400 (missing required param)")
    void replace_missingParam_returns400() throws Exception {
        mockMvc.perform(get("/replace"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /replace?text=elephant → service returns '*lephan$'")
    void replace_elephant() throws Exception {
        when(textReplaceService.replace("elephant")).thenReturn(ResponseEntity.ok("*lephan$"));

        mockMvc.perform(get("/replace").param("text", "elephant"))
                .andExpect(status().isOk())
                .andExpect(content().string("*lephan$"));
    }
}
