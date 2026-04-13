package com.tus.venueservice.controller;

import com.tus.venueservice.dto.VenueDTO;
import com.tus.venueservice.service.VenueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<VenueDTO> getVenueById(@PathVariable Long id,
                                                   @RequestParam String type) {
        return ResponseEntity.ok(venueService.getVenueById(id, type));
    }

    @GetMapping("/stadiums")
    public ResponseEntity<List<VenueDTO>> getAllStadiums() {
        return ResponseEntity.ok(venueService.getAllStadiums());
    }

    @GetMapping("/clubs")
    public ResponseEntity<List<VenueDTO>> getAllClubs() {
        return ResponseEntity.ok(venueService.getAllClubs());
    }

    @PostMapping("/stadiums")
    public ResponseEntity<VenueDTO> createStadium(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        int capacity = (Integer) body.get("capacity");
        boolean hasRoof = (Boolean) body.getOrDefault("hasRoof", false);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(venueService.createStadium(name, capacity, hasRoof));
    }

    @PostMapping("/clubs")
    public ResponseEntity<VenueDTO> createClub(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        int capacity = (Integer) body.get("capacity");
        boolean hasBar = (Boolean) body.getOrDefault("hasBar", false);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(venueService.createClub(name, capacity, hasBar));
    }
}
