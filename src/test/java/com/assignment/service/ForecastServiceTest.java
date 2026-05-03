package com.assignment.service;

import com.assignment.dto.ForecastRequest;
import com.assignment.dto.ForecastResponse;
import com.assignment.dto.OpenMeteoResponse;
import com.assignment.exception.UpstreamApiException;
import com.assignment.model.ForecastRecord;
import com.assignment.repository.ForecastRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ForecastService}.
 *
 * <p>The {@link RestTemplate} and {@link ForecastRepository} are mocked so
 * external I/O and the database are not involved.
 */
@ExtendWith(MockitoExtension.class)
class ForecastServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ForecastRepository forecastRepository;

    @InjectMocks
    private ForecastService forecastService;

    private OpenMeteoResponse validApiResponse;

    @BeforeEach
    void setUp() {
        forecastService.setForecastApiUrl("https://mock-api.test/forecast");

        // Build a valid Open-Meteo response with known values
        OpenMeteoResponse.Hourly hourly = new OpenMeteoResponse.Hourly();
        hourly.setTemperature2m(Arrays.asList(10.0, 25.0, 15.0, 30.0)); // max = 30.0
        hourly.setRelativeHumidity2m(Arrays.asList(40.0, 80.0, 60.0));  // max = 80.0
        hourly.setWindSpeed10m(Arrays.asList(5.0, 12.0, 8.0));          // max = 12.0

        validApiResponse = new OpenMeteoResponse();
        validApiResponse.setHourly(hourly);
    }

    // ─── Happy Path ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("All flags true → all three metrics stored and returned")
    void processForecast_allFlagsTrue_storesAllMetrics() {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(validApiResponse);
        when(forecastRepository.findByDate(any(LocalDate.class))).thenReturn(Optional.empty());
        when(forecastRepository.save(any(ForecastRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ForecastRequest request = new ForecastRequest(true, true, true);
        ForecastResponse response = forecastService.processForecast(request);

        assertThat(response.getMaxTemperature()).isEqualTo(30.0);
        assertThat(response.getMaxHumidity()).isEqualTo(80.0);
        assertThat(response.getMaxWindSpeed()).isEqualTo(12.0);
        assertThat(response.getDate()).isEqualTo(LocalDate.now().toString());
    }

    @Test
    @DisplayName("addTemprature=false → temperature null in stored record")
    void processForecast_temperatureFlagFalse_temperatureIsNull() {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(validApiResponse);
        when(forecastRepository.findByDate(any(LocalDate.class))).thenReturn(Optional.empty());
        when(forecastRepository.save(any(ForecastRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ForecastRequest request = new ForecastRequest(false, true, true);
        ForecastResponse response = forecastService.processForecast(request);

        assertThat(response.getMaxTemperature()).isNull();
        assertThat(response.getMaxHumidity()).isEqualTo(80.0);
        assertThat(response.getMaxWindSpeed()).isEqualTo(12.0);
    }

    @Test
    @DisplayName("addHumidity=false → humidity null in stored record")
    void processForecast_humidityFlagFalse_humidityIsNull() {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(validApiResponse);
        when(forecastRepository.findByDate(any(LocalDate.class))).thenReturn(Optional.empty());
        when(forecastRepository.save(any(ForecastRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ForecastRequest request = new ForecastRequest(true, false, true);
        ForecastResponse response = forecastService.processForecast(request);

        assertThat(response.getMaxTemperature()).isEqualTo(30.0);
        assertThat(response.getMaxHumidity()).isNull();
        assertThat(response.getMaxWindSpeed()).isEqualTo(12.0);
    }

    @Test
    @DisplayName("addWindSpeed=false → windSpeed null in stored record")
    void processForecast_windSpeedFlagFalse_windSpeedIsNull() {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(validApiResponse);
        when(forecastRepository.findByDate(any(LocalDate.class))).thenReturn(Optional.empty());
        when(forecastRepository.save(any(ForecastRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ForecastRequest request = new ForecastRequest(true, true, false);
        ForecastResponse response = forecastService.processForecast(request);

        assertThat(response.getMaxWindSpeed()).isNull();
    }

    @Test
    @DisplayName("All flags false → all metrics are null in DB record")
    void processForecast_allFlagsFalse_allMetricsNull() {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(validApiResponse);
        when(forecastRepository.findByDate(any(LocalDate.class))).thenReturn(Optional.empty());
        when(forecastRepository.save(any(ForecastRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ForecastRequest request = new ForecastRequest(false, false, false);
        ForecastResponse response = forecastService.processForecast(request);

        assertThat(response.getMaxTemperature()).isNull();
        assertThat(response.getMaxHumidity()).isNull();
        assertThat(response.getMaxWindSpeed()).isNull();
    }

    @Test
    @DisplayName("Existing record for today is updated (upsert behaviour)")
    void processForecast_existingRecord_isUpdatedNotDuplicated() {
        ForecastRecord existing = new ForecastRecord(LocalDate.now(), 20.0, 50.0, 5.0);
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(validApiResponse);
        when(forecastRepository.findByDate(any(LocalDate.class))).thenReturn(Optional.of(existing));
        when(forecastRepository.save(any(ForecastRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ForecastRequest request = new ForecastRequest(true, true, true);
        forecastService.processForecast(request);

        ArgumentCaptor<ForecastRecord> captor = ArgumentCaptor.forClass(ForecastRecord.class);
        verify(forecastRepository).save(captor.capture());

        // The same entity object should be reused (not a new one)
        assertThat(captor.getValue()).isSameAs(existing);
        assertThat(captor.getValue().getMaxTemperature()).isEqualTo(30.0);
    }

    // ─── External API Failures ────────────────────────────────────────────────

    @Test
    @DisplayName("RestClientException from RestTemplate → throws UpstreamApiException")
    void processForecast_restClientException_throwsUpstreamApiException() {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenThrow(new ResourceAccessException("Connection refused"));

        ForecastRequest request = new ForecastRequest(true, true, true);

        assertThatThrownBy(() -> forecastService.processForecast(request))
                .isInstanceOf(UpstreamApiException.class)
                .hasMessageContaining("unreachable");
    }

    @Test
    @DisplayName("External API returns null → throws UpstreamApiException")
    void processForecast_nullApiResponse_throwsUpstreamApiException() {
        when(restTemplate.getForObject(any(), eq(OpenMeteoResponse.class)))
                .thenReturn(null);

        ForecastRequest request = new ForecastRequest(true, true, true);

        assertThatThrownBy(() -> forecastService.processForecast(request))
                .isInstanceOf(UpstreamApiException.class);
    }

    // ─── computeMax helper ────────────────────────────────────────────────────

    @Test
    @DisplayName("computeMax with non-empty list returns correct maximum")
    void computeMax_nonEmptyList_returnsMax() {
        Double max = forecastService.computeMax(Arrays.asList(1.0, 99.5, 50.0));
        assertThat(max).isEqualTo(99.5);
    }

    @Test
    @DisplayName("computeMax with empty list returns null")
    void computeMax_emptyList_returnsNull() {
        Double max = forecastService.computeMax(Collections.emptyList());
        assertThat(max).isNull();
    }

    @Test
    @DisplayName("computeMax with null list returns null")
    void computeMax_nullList_returnsNull() {
        Double max = forecastService.computeMax(null);
        assertThat(max).isNull();
    }

    @Test
    @DisplayName("computeMax with single element returns that element")
    void computeMax_singleElement_returnsThatElement() {
        Double max = forecastService.computeMax(Collections.singletonList(42.0));
        assertThat(max).isEqualTo(42.0);
    }
}
