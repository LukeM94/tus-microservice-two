package com.tus.venueservice.exception;

public class VenueNotFoundException extends RuntimeException {
    public VenueNotFoundException(Long id, String type) {
        super(type + " venue not found with id: " + id);
    }
}
