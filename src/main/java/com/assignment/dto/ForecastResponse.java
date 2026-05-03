package com.assignment.dto;

/**
 * Response DTO returned after a successful forecast API call.
 * Contains the values that were persisted to the database.
 */
public class ForecastResponse {

    private String date;
    private Double maxTemperature;
    private Double maxHumidity;
    private Double maxWindSpeed;

    // --- Constructors ---

    public ForecastResponse() {}

    public ForecastResponse(String date, Double maxTemperature, Double maxHumidity, Double maxWindSpeed) {
        this.date = date;
        this.maxTemperature = maxTemperature;
        this.maxHumidity = maxHumidity;
        this.maxWindSpeed = maxWindSpeed;
    }

    // --- Getters & Setters ---

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public Double getMaxTemperature() { return maxTemperature; }
    public void setMaxTemperature(Double maxTemperature) { this.maxTemperature = maxTemperature; }

    public Double getMaxHumidity() { return maxHumidity; }
    public void setMaxHumidity(Double maxHumidity) { this.maxHumidity = maxHumidity; }

    public Double getMaxWindSpeed() { return maxWindSpeed; }
    public void setMaxWindSpeed(Double maxWindSpeed) { this.maxWindSpeed = maxWindSpeed; }
}
