package com.assignment.controller;

import com.assignment.dto.ForecastRequest;
import com.assignment.dto.ForecastResponse;
import com.assignment.exception.GlobalExceptionHandler;
import com.assignment.exception.UpstreamApiException;
import com.assignment.service.ForecastService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for {@link ForcastController} using {@link WebMvcTest}.
 *
 * <p>Validates HTTP-layer concerns: routing, request validation, and error mapping.
 * The service layer is mocked.
 */
@WebMvcTest(ForcastController.class)
@Import(GlobalExceptionHandler.class)
class ForcastControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ForecastService forecastService;

    // ─── Positive Cases ───────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /forcast with all flags true → 200 with ForecastResponse")
    void forcast_allFlagsTrue_returns200() throws Exception {
        ForecastResponse mockResponse = new ForecastResponse("2025-09-11", 30.0, 80.0, 12.0);
        when(forecastService.processForecast(any(ForecastRequest.class))).thenReturn(mockResponse);

        String requestJson = """
                {
                    "addTemprature": true,
                    "addHumidity": true,
                    "addWindSpeed": true
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2025-09-11"))
                .andExpect(jsonPath("$.maxTemperature").value(30.0))
                .andExpect(jsonPath("$.maxHumidity").value(80.0))
                .andExpect(jsonPath("$.maxWindSpeed").value(12.0));
    }

    @Test
    @DisplayName("POST /forcast with all flags false → 200 with nulls in response")
    void forcast_allFlagsFalse_returns200WithNulls() throws Exception {
        ForecastResponse mockResponse = new ForecastResponse("2025-09-11", null, null, null);
        when(forecastService.processForecast(any(ForecastRequest.class))).thenReturn(mockResponse);

        String requestJson = """
                {
                    "addTemprature": false,
                    "addHumidity": false,
                    "addWindSpeed": false
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxTemperature").doesNotExist());
    }

    // ─── Validation / Negative Cases ─────────────────────────────────────────

    @Test
    @DisplayName("POST /forcast with missing addTemprature → 400 Bad Request")
    void forcast_missingTemperature_returns400() throws Exception {
        String requestJson = """
                {
                    "addHumidity": true,
                    "addWindSpeed": true
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /forcast with missing addHumidity → 400 Bad Request")
    void forcast_missingHumidity_returns400() throws Exception {
        String requestJson = """
                {
                    "addTemprature": true,
                    "addWindSpeed": true
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /forcast with missing addWindSpeed → 400 Bad Request")
    void forcast_missingWindSpeed_returns400() throws Exception {
        String requestJson = """
                {
                    "addTemprature": true,
                    "addHumidity": true
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /forcast with empty body → 400 Bad Request")
    void forcast_emptyBody_returns400() throws Exception {
        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /forcast with no body → 400 Bad Request")
    void forcast_noBody_returns400() throws Exception {
        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    // ─── Error Propagation ────────────────────────────────────────────────────

    @Test
    @DisplayName("Service throws UpstreamApiException → 502 with structured error body")
    void forcast_upstreamApiException_returns502() throws Exception {
        when(forecastService.processForecast(any(ForecastRequest.class)))
                .thenThrow(new UpstreamApiException("Connection to the upstream is unreachable"));

        String requestJson = """
                {
                    "addTemprature": true,
                    "addHumidity": true,
                    "addWindSpeed": true
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.error").value("Upstream API Unreachable"))
                .andExpect(jsonPath("$.message").value("Connection to the upstream is unreachable"))
                .andExpect(jsonPath("$.path").value("/forcast"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Service throws RuntimeException → 500 Internal Server Error")
    void forcast_genericException_returns500() throws Exception {
        when(forecastService.processForecast(any(ForecastRequest.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        String requestJson = """
                {
                    "addTemprature": true,
                    "addHumidity": true,
                    "addWindSpeed": true
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
