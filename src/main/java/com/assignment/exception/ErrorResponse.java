package com.assignment.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * Standardised error response body used by the global exception handler.
 *
 * <p>Example JSON:
 * <pre>{@code
 * {
 *   "timestamp": "2025-09-11T01:32:01.493523327",
 *   "status": 502,
 *   "error": "Upstream API Unreachable",
 *   "message": "Connection to the upstream is unreachable",
 *   "path": "/api/v1/forcast"
 * }
 * }</pre>
 */
public class ErrorResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS")
    private LocalDateTime timestamp;

    private int status;
    private String error;
    private String message;
    private String path;

    // --- Constructors ---

    public ErrorResponse() {}

    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    // --- Getters & Setters ---

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
}
