package com.assignment.service;

import com.assignment.dto.ForecastRequest;
import com.assignment.dto.ForecastResponse;
import com.assignment.dto.OpenMeteoResponse;
import com.assignment.exception.UpstreamApiException;
import com.assignment.model.ForecastRecord;
import com.assignment.repository.ForecastRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for the Forecast API (Task 2).
 *
 * <p>Responsibilities:
 * <ol>
 *   <li>Call the Open-Meteo external API to retrieve hourly forecast data.</li>
 *   <li>Derive the maximum temperature, humidity, and wind-speed from the hourly arrays.</li>
 *   <li>Persist the requested metrics against today's date in the database.</li>
 *   <li>Return a {@link ForecastResponse} summarising what was saved.</li>
 * </ol>
 *
 * <p>Error handling:
 * <ul>
 *   <li>External API unreachable → throws {@link UpstreamApiException} (→ 502)</li>
 *   <li>Any other unexpected failure → propagated as-is (→ 500 via global handler)</li>
 * </ul>
 */
@Service
public class ForecastService {

    private final RestTemplate restTemplate;
    private final ForecastRepository forecastRepository;

    @Value("${forecast.api.url}")
    private String forecastApiUrl;

    public ForecastService(RestTemplate restTemplate, ForecastRepository forecastRepository) {
        this.restTemplate = restTemplate;
        this.forecastRepository = forecastRepository;
    }

    /**
     * Fetches forecast data from the Open-Meteo API, extracts the requested metrics,
     * stores them in the database, and returns a summary response.
     *
     * @param request the caller's preferences (which metrics to store)
     * @return a {@link ForecastResponse} with the stored values
     * @throws UpstreamApiException if the external API cannot be reached
     */
    public ForecastResponse processForecast(ForecastRequest request) {

        // 1. Call external forecast API
        OpenMeteoResponse apiResponse = fetchFromExternalApi();

        // 2. Extract max values from hourly data
        OpenMeteoResponse.Hourly hourly = apiResponse.getHourly();

        Double maxTemperature = request.getAddTemprature()
                ? computeMax(hourly.getTemperature2m()) : null;

        Double maxHumidity = request.getAddHumidity()
                ? computeMax(hourly.getRelativeHumidity2m()) : null;

        Double maxWindSpeed = request.getAddWindSpeed()
                ? computeMax(hourly.getWindSpeed10m()) : null;

        // 3. Persist to database (upsert by today's date)
        LocalDate today = LocalDate.now();
        ForecastRecord record = forecastRepository.findByDate(today)
                .orElse(new ForecastRecord());

        record.setDate(today);
        record.setMaxTemperature(maxTemperature);
        record.setMaxHumidity(maxHumidity);
        record.setMaxWindSpeed(maxWindSpeed);

        forecastRepository.save(record);

        // 4. Build and return response
        return new ForecastResponse(
                today.toString(),
                maxTemperature,
                maxHumidity,
                maxWindSpeed
        );
    }

    /**
     * Calls the Open-Meteo REST API and deserialises the response.
     *
     * @return the parsed {@link OpenMeteoResponse}
     * @throws UpstreamApiException if the HTTP call fails for any reason
     */
    OpenMeteoResponse fetchFromExternalApi() {
        try {
            OpenMeteoResponse response = restTemplate.getForObject(forecastApiUrl, OpenMeteoResponse.class);
            if (response == null) {
                throw new UpstreamApiException("Connection to the upstream is unreachable");
            }
            return response;
        } catch (RestClientException ex) {
            throw new UpstreamApiException("Connection to the upstream is unreachable", ex);
        }
    }

    /**
     * Returns the maximum value from a list of doubles.
     *
     * @param values a non-null list of forecast values
     * @return the highest value in the list, or {@code null} if the list is empty or null
     */
    Double computeMax(List<Double> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.stream()
                .filter(v -> v != null)
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);
    }

    // Package-private setter used in unit tests to inject the API URL without Spring context
    void setForecastApiUrl(String forecastApiUrl) {
        this.forecastApiUrl = forecastApiUrl;
    }
}
