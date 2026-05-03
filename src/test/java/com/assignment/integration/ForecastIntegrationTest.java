package com.assignment.integration;

import com.assignment.dto.OpenMeteoResponse;
import com.assignment.repository.ForecastRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests that start the full Spring context and exercise the APIs end-to-end.
 *
 * <p>The external {@link RestTemplate} is mocked so no real HTTP calls are made,
 * but all other layers (controller → service → repository → H2) are real.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ForecastIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ForecastRepository forecastRepository;

    @MockitoBean
    private RestTemplate restTemplate;

    @BeforeEach
    void cleanDatabase() {
        forecastRepository.deleteAll();
    }

    private OpenMeteoResponse buildMockApiResponse() {
        OpenMeteoResponse.Hourly hourly = new OpenMeteoResponse.Hourly();
        hourly.setTemperature2m(Arrays.asList(10.0, 35.0, 20.0));   // max = 35.0
        hourly.setRelativeHumidity2m(Arrays.asList(50.0, 85.0, 70.0)); // max = 85.0
        hourly.setWindSpeed10m(Arrays.asList(3.0, 15.0, 9.0));          // max = 15.0
        hourly.setTime(Arrays.asList("2025-09-11T00:00", "2025-09-11T01:00", "2025-09-11T02:00"));

        OpenMeteoResponse response = new OpenMeteoResponse();
        response.setHourly(hourly);
        return response;
    }

    // ─── Task 1 Integration ───────────────────────────────────────────────────

    @Test
    @DisplayName("[Integration] GET /replace?text=elephant → 200 '*lephan$'")
    void textReplace_elephant_endToEnd() throws Exception {
        mockMvc.perform(get("/replace").param("text", "elephant"))
                .andExpect(status().isOk())
                .andExpect(content().string("*lephan$"));
    }

    @Test
    @DisplayName("[Integration] GET /replace?text=hi → 200 empty body")
    void textReplace_twoChars_endToEnd() throws Exception {
        mockMvc.perform(get("/replace").param("text", "hi"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("[Integration] GET /replace?text=a → 400 Bad Request")
    void textReplace_singleChar_endToEnd() throws Exception {
        mockMvc.perform(get("/replace").param("text", "a"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("[Integration] GET /replace?text=My+Test+Project → '*y Test Projec$'")
    void textReplace_withSpaces_endToEnd() throws Exception {
        mockMvc.perform(get("/replace").param("text", "My Test Project"))
                .andExpect(status().isOk())
                .andExpect(content().string("*y Test Projec$"));
    }

    // ─── Task 2 Integration: Happy Path ──────────────────────────────────────

    @Test
    @DisplayName("[Integration] POST /forcast all-true → 200, record persisted in DB")
    void forecast_allFlagsTrue_persistsToDatabase() throws Exception {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(buildMockApiResponse());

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
                .andExpect(jsonPath("$.maxTemperature").value(35.0))
                .andExpect(jsonPath("$.maxHumidity").value(85.0))
                .andExpect(jsonPath("$.maxWindSpeed").value(15.0))
                .andExpect(jsonPath("$.date").exists());

        // Verify the record is actually in the database
        assertThat(forecastRepository.count()).isEqualTo(1);
        forecastRepository.findAll().forEach(r -> {
            assertThat(r.getMaxTemperature()).isEqualTo(35.0);
            assertThat(r.getMaxHumidity()).isEqualTo(85.0);
            assertThat(r.getMaxWindSpeed()).isEqualTo(15.0);
        });
    }

    @Test
    @DisplayName("[Integration] POST /forcast partial flags → only selected metrics stored")
    void forecast_partialFlags_onlySelectedMetricsPersisted() throws Exception {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(buildMockApiResponse());

        String requestJson = """
                {
                    "addTemprature": true,
                    "addHumidity": false,
                    "addWindSpeed": false
                }
                """;

        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxTemperature").value(35.0))
                .andExpect(jsonPath("$.maxHumidity").doesNotExist())
                .andExpect(jsonPath("$.maxWindSpeed").doesNotExist());
    }

    @Test
    @DisplayName("[Integration] Second POST for same day → upserts existing record")
    void forecast_calledTwiceSameDay_upsertsBehavior() throws Exception {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(buildMockApiResponse());

        String requestJson = """
                {
                    "addTemprature": true,
                    "addHumidity": true,
                    "addWindSpeed": true
                }
                """;

        // First call
        mockMvc.perform(post("/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)).andExpect(status().isOk());

        // Second call (same day)
        mockMvc.perform(post("/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)).andExpect(status().isOk());

        // Only one record should exist for today
        assertThat(forecastRepository.count()).isEqualTo(1);
    }

    // ─── Task 2 Integration: Validation Failures ──────────────────────────────

    @Test
    @DisplayName("[Integration] POST /forcast missing field → 400 with error body")
    void forecast_missingField_returns400WithErrorBody() throws Exception {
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
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/forcast"));
    }

    @Test
    @DisplayName("[Integration] POST /forcast empty body → 400")
    void forecast_emptyBody_returns400() throws Exception {
        mockMvc.perform(post("/forcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ─── Task 2 Integration: Upstream Failures ────────────────────────────────

    @Test
    @DisplayName("[Integration] External API unreachable → 502 with correct error structure")
    void forecast_externalApiDown_returns502() throws Exception {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenThrow(new ResourceAccessException("Connection refused"));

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

        // No record should be persisted on upstream failure
        assertThat(forecastRepository.count()).isEqualTo(0);
    }

    @Test
    @DisplayName("[Integration] External API returns null → 502")
    void forecast_externalApiReturnsNull_returns502() throws Exception {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(null);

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
                .andExpect(jsonPath("$.status").value(502));
    }
}
