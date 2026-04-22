package com.smartcampus.exception;

// thrown when trying to delete a room that still has sensors - maps to 409 Conflict
public class RoomNotEmptyException extends RuntimeException {

    public RoomNotEmptyException(String message) {
        super(message);
    }
}
