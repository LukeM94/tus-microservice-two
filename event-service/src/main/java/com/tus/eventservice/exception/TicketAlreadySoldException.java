package com.tus.eventservice.exception;

import java.util.UUID;

public class TicketAlreadySoldException extends RuntimeException {
    public TicketAlreadySoldException(UUID uuid) {
        super("Ticket already sold: " + uuid);
    }
}
