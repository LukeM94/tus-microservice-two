package com.tus.eventservice.client;

import com.tus.eventservice.dto.VenueDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class VenueClientFallbackFactory implements FallbackFactory<VenueClient> {

    private static final Logger log = LoggerFactory.getLogger(VenueClientFallbackFactory.class);

    @Override
    public VenueClient create(Throwable cause) {
        log.error("venue-service call failed — circuit breaker fallback activated. Cause: {}",
                cause.getMessage());
        return (id, type) -> new VenueDTO(id, type, "Venue Unavailable", 0, null, null);
    }
}
