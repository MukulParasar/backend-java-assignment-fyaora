package com.assignment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO that maps the response from the Open-Meteo external forecast API.
 *
 * <p>Only the fields needed for this assignment are mapped; all other fields
 * are ignored via {@code @JsonIgnoreProperties(ignoreUnknown = true)}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenMeteoResponse {

    /** Hourly forecast data block containing arrays of values. */
    @JsonProperty("hourly")
    private Hourly hourly;

    public Hourly getHourly() { return hourly; }
    public void setHourly(Hourly hourly) { this.hourly = hourly; }

    /**
     * Inner class representing the "hourly" block of the Open-Meteo response.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Hourly {

        /** ISO-8601 timestamps for each hourly forecast entry. */
        @JsonProperty("time")
        private List<String> time;

        /** Hourly temperature values at 2 m height (°C). */
        @JsonProperty("temperature_2m")
        private List<Double> temperature2m;

        /** Hourly relative humidity values at 2 m height (%). */
        @JsonProperty("relative_humidity_2m")
        private List<Double> relativeHumidity2m;

        /** Hourly wind speed values at 10 m height (km/h). */
        @JsonProperty("wind_speed_10m")
        private List<Double> windSpeed10m;

        // --- Getters & Setters ---

        public List<String> getTime() { return time; }
        public void setTime(List<String> time) { this.time = time; }

        public List<Double> getTemperature2m() { return temperature2m; }
        public void setTemperature2m(List<Double> temperature2m) { this.temperature2m = temperature2m; }

        public List<Double> getRelativeHumidity2m() { return relativeHumidity2m; }
        public void setRelativeHumidity2m(List<Double> relativeHumidity2m) {
            this.relativeHumidity2m = relativeHumidity2m;
        }

        public List<Double> getWindSpeed10m() { return windSpeed10m; }
        public void setWindSpeed10m(List<Double> windSpeed10m) { this.windSpeed10m = windSpeed10m; }
    }
}
