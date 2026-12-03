package com.eventsphere.controller;

import com.eventsphere.dto.CreateEventRequest;
import com.eventsphere.dto.DashboardResponse;
import com.eventsphere.dto.EventResponse;
import com.eventsphere.exception.AdminForbiddenException;
import com.eventsphere.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller providing the event dashboard data.
 */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /** Same lists as the dashboard, open to everyone so the landing page can show what is on. Event data only, no user data. */
    @GetMapping("/public")
    public ResponseEntity<DashboardResponse> getPublicEvents() {
        return ResponseEntity.ok(eventService.getDashboardData());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(eventService.getDashboardData());
    }

    /** Creates a new event. Restricted to users with the ADMIN role in their login token. */
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
            @RequestBody CreateEventRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        if (!"ADMIN".equals(jwt.getClaimAsString("role"))) {
            throw new AdminForbiddenException("Only admins can add events.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(request));
    }
}
