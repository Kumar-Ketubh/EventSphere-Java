package com.eventsphere.service;

import com.eventsphere.dto.CreateEventRequest;
import com.eventsphere.dto.DashboardResponse;
import com.eventsphere.dto.EventResponse;

/**
 * Service interface for event-related operations.
 * Implementation: {@link com.eventsphere.service.impl.EventServiceImpl}
 */
public interface EventService {

    /**
     * Computes the dashboard data by categorizing all events against
     * the current system time ({@code LocalDateTime.now()}).
     *
     * @return a {@link DashboardResponse} containing live, upcoming, and previous event lists
     */
    DashboardResponse getDashboardData();

    /**
     * Validates and creates a new event with zero booked seats.
     *
     * @param request event details from the admin form
     * @return the saved event as an {@link EventResponse}
     */
    EventResponse createEvent(CreateEventRequest request);
}
