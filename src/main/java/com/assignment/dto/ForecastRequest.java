package com.assignment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for the Forecast API (Task 2).
 *
 * <p>All three boolean fields are mandatory. If any are absent,
 * validation will reject the request with 400 Bad Request.
 */
public class ForecastRequest {

    /** Whether to include maximum temperature in the stored forecast. */
    @NotNull(message = "addTemprature is required")
    @JsonProperty("addTemprature")
    private Boolean addTemprature;

    /** Whether to include maximum relative humidity in the stored forecast. */
    @NotNull(message = "addHumidity is required")
    @JsonProperty("addHumidity")
    private Boolean addHumidity;

    /** Whether to include maximum wind speed in the stored forecast. */
    @NotNull(message = "addWindSpeed is required")
    @JsonProperty("addWindSpeed")
    private Boolean addWindSpeed;

    // --- Constructors ---

    public ForecastRequest() {}

    public ForecastRequest(Boolean addTemprature, Boolean addHumidity, Boolean addWindSpeed) {
        this.addTemprature = addTemprature;
        this.addHumidity = addHumidity;
        this.addWindSpeed = addWindSpeed;
    }

    // --- Getters & Setters ---

    public Boolean getAddTemprature() {
        return addTemprature;
    }

    public void setAddTemprature(Boolean addTemprature) {
        this.addTemprature = addTemprature;
    }

    public Boolean getAddHumidity() {
        return addHumidity;
    }

    public void setAddHumidity(Boolean addHumidity) {
        this.addHumidity = addHumidity;
    }

    public Boolean getAddWindSpeed() {
        return addWindSpeed;
    }

    public void setAddWindSpeed(Boolean addWindSpeed) {
        this.addWindSpeed = addWindSpeed;
    }
}
