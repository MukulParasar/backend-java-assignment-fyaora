package com.assignment.controller;

import com.assignment.dto.ForecastRequest;
import com.assignment.dto.ForecastResponse;
import com.assignment.service.ForecastService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the Forecast API (Task 2).
 *
 * <p>Note: the endpoint path "forcast" intentionally preserves the typo from the
 * assignment specification so that the API contract matches exactly.
 *
 * <p>Accepts a JSON body specifying which metrics to record:
 * <pre>{@code
 * {
 *   "addTemprature": true,
 *   "addHumidity":   false,
 *   "addWindSpeed":  true
 * }
 * }</pre>
 *
 * <p>All three fields are mandatory. Missing fields return 400.
 * External API failures return 502. All other errors return 500.
 */
@RestController
public class ForcastController {

    private final ForecastService forecastService;

    public ForcastController(ForecastService forecastService) {
        this.forecastService = forecastService;
    }

    /**
     * Processes a forecast request: fetches external data, stores in DB, returns summary.
     *
     * @param request the mandatory boolean flags indicating which metrics to persist
     * @return 200 OK with a {@link ForecastResponse} on success;
     *         error response on failure (400 / 502 / 500)
     */
    @PostMapping("/forcast")
    public ResponseEntity<ForecastResponse> getForecast(@Valid @RequestBody ForecastRequest request) {
        ForecastResponse response = forecastService.processForecast(request);
        return ResponseEntity.ok(response);
    }
}
