package com.smartcampus.exception;

// thrown when a sensor references a room that doesn't exist - maps to 422
public class LinkedResourceNotFoundException extends RuntimeException {

    public LinkedResourceNotFoundException(String message) {
        super(message);
    }
}
