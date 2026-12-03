package com.eventsphere.exception;

/** Thrown when an event creation request has missing or invalid fields. */
public class InvalidEventException extends RuntimeException {
    public InvalidEventException(String message) {
        super(message);
    }
}
