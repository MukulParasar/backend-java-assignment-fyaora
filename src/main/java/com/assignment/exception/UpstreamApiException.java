package com.assignment.exception;

/**
 * Thrown when the upstream Open-Meteo API is unreachable or returns an error.
 * Results in a 502 Bad Gateway response to the caller.
 */
public class UpstreamApiException extends RuntimeException {

    public UpstreamApiException(String message) {
        super(message);
    }

    public UpstreamApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
