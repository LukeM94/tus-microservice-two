package com.tus.eventservice.exception;

import java.util.UUID;

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(UUID uuid) {
        super("Event not found with id: " + uuid);
    }
}
