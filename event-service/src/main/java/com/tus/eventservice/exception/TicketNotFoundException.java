package com.tus.eventservice.exception;

import java.util.UUID;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(UUID uuid) {
        super("Ticket not found with id: " + uuid);
    }
}
