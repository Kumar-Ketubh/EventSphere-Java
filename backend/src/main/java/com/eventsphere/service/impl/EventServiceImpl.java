package com.eventsphere.service.impl;

import com.eventsphere.dto.CreateEventRequest;
import com.eventsphere.dto.DashboardResponse;
import com.eventsphere.dto.EventResponse;
import com.eventsphere.entity.Event;
import com.eventsphere.exception.InvalidEventException;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.service.EventService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link EventService} providing dynamic event categorization.
 */
@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public DashboardResponse getDashboardData() {
        LocalDateTime now = LocalDateTime.now();

        List<EventResponse> live = eventRepository.findLiveEvents(now)
                .stream().map(this::mapToEventResponse).collect(Collectors.toList());

        List<EventResponse> upcoming = eventRepository.findUpcomingEvents(now)
                .stream().map(this::mapToEventResponse).collect(Collectors.toList());

        List<EventResponse> previous = eventRepository.findPreviousEvents(now)
                .stream().map(this::mapToEventResponse).collect(Collectors.toList());

        return DashboardResponse.builder()
                .live(live)
                .upcoming(upcoming)
                .previous(previous)
                .build();
    }

    @Override
    public EventResponse createEvent(CreateEventRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw new InvalidEventException("Event title is required.");
        }
        if (request.venue() == null || request.venue().isBlank()) {
            throw new InvalidEventException("Event venue is required.");
        }
        if (request.title().trim().length() > 255) {
            throw new InvalidEventException("Event title must be 255 characters or fewer.");
        }
        if (request.venue().trim().length() > 255) {
            throw new InvalidEventException("Event venue must be 255 characters or fewer.");
        }
        if (request.description() != null && request.description().trim().length() > 1000) {
            throw new InvalidEventException("Event description must be 1000 characters or fewer.");
        }
        if (request.startTime() == null || request.endTime() == null) {
            throw new InvalidEventException("Start time and end time are required.");
        }
        if (!request.endTime().isAfter(request.startTime())) {
            throw new InvalidEventException("End time must be after start time.");
        }
        if (request.totalSeats() <= 0) {
            throw new InvalidEventException("Total seats must be greater than zero.");
        }

        Event event = Event.builder()
                .title(request.title().trim())
                .description(request.description() == null ? "" : request.description().trim())
                .venue(request.venue().trim())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .totalSeats(request.totalSeats())
                .bookedSeats(0)
                .build();

        return mapToEventResponse(eventRepository.save(event));
    }

    private EventResponse mapToEventResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .venue(event.getVenue())
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .totalSeats(event.getTotalSeats())
                .bookedSeats(event.getBookedSeats())
                .build();
    }
}
