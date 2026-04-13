package com.tus.eventservice.service;

import com.tus.eventservice.client.VenueClient;
import com.tus.eventservice.domain.Event;
import com.tus.eventservice.domain.Ticket;
import com.tus.eventservice.dto.EventDTO;
import com.tus.eventservice.dto.TicketDTO;
import com.tus.eventservice.dto.VenueDTO;
import com.tus.eventservice.exception.EventNotFoundException;
import com.tus.eventservice.exception.TicketAlreadySoldException;
import com.tus.eventservice.exception.TicketNotFoundException;
import com.tus.eventservice.repository.EventRepository;
import com.tus.eventservice.repository.TicketRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final VenueClient venueClient;

    public EventService(EventRepository eventRepository,
                        TicketRepository ticketRepository,
                        VenueClient venueClient) {
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.venueClient = venueClient;
    }

    public Page<EventDTO> getAllEvents(Pageable pageable) {
        return eventRepository.findAll(pageable).map(this::toEventDTOWithVenue);
    }

    public Page<EventDTO> searchEvents(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return eventRepository.findByShowTimeBetween(from, to, pageable).map(this::toEventDTOWithVenue);
    }

    public EventDTO getEvent(UUID uuid) {
        Event event = eventRepository.findByUuid(uuid)
                .orElseThrow(() -> new EventNotFoundException(uuid));
        return toEventDTOWithVenue(event);
    }

    public List<TicketDTO> getAllTickets(UUID eventUuid) {
        Event event = eventRepository.findByUuid(eventUuid)
                .orElseThrow(() -> new EventNotFoundException(eventUuid));
        return event.getTickets().stream().map(this::toTicketDTO).toList();
    }

    @Transactional
    public EventDTO createEvent(EventDTO dto) {
        Event event = new Event(
                UUID.randomUUID(),
                dto.getArtist(),
                dto.getVenueId(),
                dto.getVenueType(),
                dto.getShowTime()
        );
        if (dto.getTickets() != null) {
            dto.getTickets().forEach(tdto ->
                    event.addTicket(new Ticket(UUID.randomUUID(), tdto.getPrice(), tdto.getSeatNumber())));
        }
        return toEventDTOWithVenue(eventRepository.save(event));
    }

    @Transactional
    public EventDTO updateEvent(UUID uuid, EventDTO dto) {
        Event event = eventRepository.findByUuid(uuid)
                .orElseThrow(() -> new EventNotFoundException(uuid));
        event.setArtist(dto.getArtist());
        event.setVenueId(dto.getVenueId());
        event.setVenueType(dto.getVenueType());
        event.setShowTime(dto.getShowTime());
        return toEventDTOWithVenue(eventRepository.save(event));
    }

    @Transactional
    public void deleteEvent(UUID uuid) {
        Event event = eventRepository.findByUuid(uuid)
                .orElseThrow(() -> new EventNotFoundException(uuid));
        eventRepository.delete(event);
    }

    @Transactional
    public TicketDTO addTicket(UUID eventUuid, TicketDTO dto) {
        Event event = eventRepository.findByUuid(eventUuid)
                .orElseThrow(() -> new EventNotFoundException(eventUuid));
        Ticket ticket = new Ticket(UUID.randomUUID(), dto.getPrice(), dto.getSeatNumber());
        event.addTicket(ticket);
        eventRepository.save(event);
        return toTicketDTO(ticket);
    }

    @Transactional
    public TicketDTO updateTicket(UUID eventUuid, UUID ticketUuid, TicketDTO dto) {
        Event event = eventRepository.findByUuid(eventUuid)
                .orElseThrow(() -> new EventNotFoundException(eventUuid));
        Ticket ticket = findTicketInEvent(event, ticketUuid);
        ticket.setPrice(dto.getPrice());
        ticket.setSeatNumber(dto.getSeatNumber());
        if (dto.getSold() != null) ticket.setSold(dto.getSold());
        return toTicketDTO(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketDTO bookTicket(UUID eventUuid, UUID ticketUuid) {
        Event event = eventRepository.findByUuid(eventUuid)
                .orElseThrow(() -> new EventNotFoundException(eventUuid));
        Ticket ticket = findTicketInEvent(event, ticketUuid);
        if (ticket.isSold()) throw new TicketAlreadySoldException(ticketUuid);
        ticket.setSold(true);
        return toTicketDTO(ticketRepository.save(ticket));
    }

    @Transactional
    public void deleteTicket(UUID eventUuid, UUID ticketUuid) {
        Event event = eventRepository.findByUuid(eventUuid)
                .orElseThrow(() -> new EventNotFoundException(eventUuid));
        Ticket ticket = findTicketInEvent(event, ticketUuid);
        event.removeTicket(ticket);
        eventRepository.save(event);
    }

    private Ticket findTicketInEvent(Event event, UUID ticketUuid) {
        return event.getTickets().stream()
                .filter(t -> t.getUuid().equals(ticketUuid))
                .findFirst()
                .orElseThrow(() -> new TicketNotFoundException(ticketUuid));
    }

    private EventDTO toEventDTOWithVenue(Event event) {
        VenueDTO venue = fetchVenue(event.getVenueId(), event.getVenueType());
        List<TicketDTO> tickets = event.getTickets().stream().map(this::toTicketDTO).toList();
        return new EventDTO(event.getUuid(), event.getArtist(), event.getVenueId(),
                event.getVenueType(), event.getShowTime(), tickets, venue);
    }

    @Retry(name = "venue-service", fallbackMethod = "fetchVenueFallback")
    @CircuitBreaker(name = "venue-service", fallbackMethod = "fetchVenueFallback")
    public VenueDTO fetchVenue(Long venueId, String venueType) {
        return venueClient.getVenueById(venueId, venueType);
    }

    public VenueDTO fetchVenueFallback(Long venueId, String venueType, Throwable cause) {
        log.error("venue-service call failed — circuit breaker / retry fallback activated. Cause: {}",
                cause.getMessage());
        return new VenueDTO(venueId, venueType, "Venue Unavailable", 0, null, null);
    }

    private TicketDTO toTicketDTO(Ticket ticket) {
        return new TicketDTO(ticket.getUuid(), ticket.getPrice(), ticket.getSeatNumber(), ticket.isSold());
    }
}
