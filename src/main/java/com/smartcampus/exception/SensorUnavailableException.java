package com.smartcampus.exception;

// thrown when trying to post a reading to a sensor under MAINTENANCE - maps to 403
public class SensorUnavailableException extends RuntimeException {

    public SensorUnavailableException(String message) {
        super(message);
    }
}
