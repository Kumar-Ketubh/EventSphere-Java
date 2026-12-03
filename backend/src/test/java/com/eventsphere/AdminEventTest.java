package com.eventsphere;

import com.eventsphere.controller.EventController;
import com.eventsphere.dto.CreateEventRequest;
import com.eventsphere.dto.EventResponse;
import com.eventsphere.entity.Event;
import com.eventsphere.exception.AdminForbiddenException;
import com.eventsphere.exception.GlobalExceptionHandler;
import com.eventsphere.exception.InvalidEventException;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.service.impl.EventServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Admin event creation: ADMIN creates an event, STUDENT is forbidden, invalid input is rejected. */
class AdminEventTest {

    private final EventRepository events = mock(EventRepository.class);
    private final EventController controller = new EventController(new EventServiceImpl(events));
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private static Jwt tokenWithRole(String role) {
        return new Jwt("t", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("alg", "HS256"), Map.of("sub", "1", "role", role));
    }

    @Test
    void adminCanCreateEvent() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = start.plusHours(2);
        when(events.save(any(Event.class))).thenAnswer(inv -> {
            Event e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        var res = controller.createEvent(
                new CreateEventRequest("AI Seminar", "Intro to LLMs", "Hall B", start, end, 120),
                tokenWithRole("ADMIN"));

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        EventResponse body = res.getBody();
        assertEquals(10L, body.getId());
        assertEquals("AI Seminar", body.getTitle());
        assertEquals(120, body.getTotalSeats());
        assertEquals(0, body.getBookedSeats());
    }

    @Test
    void studentCannotCreateEvent() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        AdminForbiddenException ex = assertThrows(AdminForbiddenException.class, () ->
                controller.createEvent(
                        new CreateEventRequest("AI Seminar", "Desc", "Hall B", start, start.plusHours(2), 50),
                        tokenWithRole("STUDENT")));
        assertEquals(HttpStatus.FORBIDDEN, handler.handleAdminForbidden(ex).getStatusCode());
        verify(events, never()).save(any(Event.class));
    }

    @Test
    void invalidDatesOrSeatsAreRejected() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        InvalidEventException badTime = assertThrows(InvalidEventException.class, () ->
                controller.createEvent(
                        new CreateEventRequest("AI Seminar", "Desc", "Hall B", start, start.minusHours(1), 50),
                        tokenWithRole("ADMIN")));
        assertEquals(HttpStatus.BAD_REQUEST, handler.handleInvalidEvent(badTime).getStatusCode());

        InvalidEventException badSeats = assertThrows(InvalidEventException.class, () ->
                controller.createEvent(
                        new CreateEventRequest("AI Seminar", "Desc", "Hall B", start, start.plusHours(2), 0),
                        tokenWithRole("ADMIN")));
        assertEquals(HttpStatus.BAD_REQUEST, handler.handleInvalidEvent(badSeats).getStatusCode());
        verify(events, never()).save(any(Event.class));
    }
}
