package com.eventsphere.dto;

import java.time.LocalDateTime;

/** Request payload for creating a new event from the admin panel. */
public record CreateEventRequest(
        String title,
        String description,
        String venue,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int totalSeats) {
}
