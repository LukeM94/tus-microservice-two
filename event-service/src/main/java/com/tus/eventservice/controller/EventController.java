package com.tus.eventservice.controller;

import com.tus.eventservice.dto.EventDTO;
import com.tus.eventservice.dto.TicketDTO;
import com.tus.eventservice.service.EventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<Page<EventDTO>> getAllEvents(Pageable pageable) {
        return ResponseEntity.ok(eventService.getAllEvents(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<EventDTO>> searchEvents(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Pageable pageable) {
        return ResponseEntity.ok(eventService.searchEvents(from, to, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDTO> getEvent(@PathVariable UUID id) {
        return ResponseEntity.ok(eventService.getEvent(id));
    }

    @GetMapping("/{id}/tickets")
    public ResponseEntity<List<TicketDTO>> getTickets(@PathVariable UUID id) {
        return ResponseEntity.ok(eventService.getAllTickets(id));
    }

    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@Valid @RequestBody EventDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable UUID id,
                                                 @Valid @RequestBody EventDTO dto) {
        return ResponseEntity.ok(eventService.updateEvent(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable UUID id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/tickets")
    public ResponseEntity<TicketDTO> addTicket(@PathVariable UUID id,
                                                @Valid @RequestBody TicketDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.addTicket(id, dto));
    }

    @PutMapping("/{eventId}/tickets/{ticketId}")
    public ResponseEntity<TicketDTO> updateTicket(@PathVariable UUID eventId,
                                                   @PathVariable UUID ticketId,
                                                   @Valid @RequestBody TicketDTO dto) {
        return ResponseEntity.ok(eventService.updateTicket(eventId, ticketId, dto));
    }

    @PostMapping("/{eventId}/tickets/{ticketId}/book")
    public ResponseEntity<TicketDTO> bookTicket(@PathVariable UUID eventId,
                                                 @PathVariable UUID ticketId) {
        return ResponseEntity.ok(eventService.bookTicket(eventId, ticketId));
    }

    @DeleteMapping("/{eventId}/tickets/{ticketId}")
    public ResponseEntity<Void> deleteTicket(@PathVariable UUID eventId,
                                              @PathVariable UUID ticketId) {
        eventService.deleteTicket(eventId, ticketId);
        return ResponseEntity.noContent().build();
    }
}
