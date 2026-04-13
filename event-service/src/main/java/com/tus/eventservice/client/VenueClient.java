package com.tus.eventservice.client;

import com.tus.eventservice.dto.VenueDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "venue-service")
public interface VenueClient {

    @GetMapping("/api/venues/{id}")
    VenueDTO getVenueById(@PathVariable("id") Long id, @RequestParam("type") String type);
}
