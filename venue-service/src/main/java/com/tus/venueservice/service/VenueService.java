package com.tus.venueservice.service;

import com.tus.venueservice.domain.Club;
import com.tus.venueservice.domain.Stadium;
import com.tus.venueservice.dto.VenueDTO;
import com.tus.venueservice.exception.VenueNotFoundException;
import com.tus.venueservice.repository.ClubRepository;
import com.tus.venueservice.repository.StadiumRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VenueService {

    private final StadiumRepository stadiumRepository;
    private final ClubRepository clubRepository;

    public VenueService(StadiumRepository stadiumRepository, ClubRepository clubRepository) {
        this.stadiumRepository = stadiumRepository;
        this.clubRepository = clubRepository;
    }

    public VenueDTO getVenueById(Long id, String type) {
        return switch (type.toUpperCase()) {
            case "STADIUM" -> {
                Stadium s = stadiumRepository.findById(id)
                        .orElseThrow(() -> new VenueNotFoundException(id, "STADIUM"));
                yield new VenueDTO(s.getId(), "STADIUM", s.getName(), s.getCapacity(), s.isHasRoof(), null);
            }
            case "CLUB" -> {
                Club c = clubRepository.findById(id)
                        .orElseThrow(() -> new VenueNotFoundException(id, "CLUB"));
                yield new VenueDTO(c.getId(), "CLUB", c.getName(), c.getCapacity(), null, c.isHasBar());
            }
            default -> throw new IllegalArgumentException("Unknown venue type: " + type);
        };
    }

    public List<VenueDTO> getAllStadiums() {
        return stadiumRepository.findAll().stream()
                .map(s -> new VenueDTO(s.getId(), "STADIUM", s.getName(), s.getCapacity(), s.isHasRoof(), null))
                .toList();
    }

    public List<VenueDTO> getAllClubs() {
        return clubRepository.findAll().stream()
                .map(c -> new VenueDTO(c.getId(), "CLUB", c.getName(), c.getCapacity(), null, c.isHasBar()))
                .toList();
    }

    @Transactional
    public VenueDTO createStadium(String name, int capacity, boolean hasRoof) {
        Stadium s = stadiumRepository.save(new Stadium(name, capacity, hasRoof));
        return new VenueDTO(s.getId(), "STADIUM", s.getName(), s.getCapacity(), s.isHasRoof(), null);
    }

    @Transactional
    public VenueDTO createClub(String name, int capacity, boolean hasBar) {
        Club c = clubRepository.save(new Club(name, capacity, hasBar));
        return new VenueDTO(c.getId(), "CLUB", c.getName(), c.getCapacity(), null, c.isHasBar());
    }
}
