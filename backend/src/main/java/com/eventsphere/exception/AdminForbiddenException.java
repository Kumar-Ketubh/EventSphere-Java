package com.eventsphere.exception;

/** Thrown when a non-admin user tries to perform an admin-only action. */
public class AdminForbiddenException extends RuntimeException {
    public AdminForbiddenException(String message) {
        super(message);
    }
}
