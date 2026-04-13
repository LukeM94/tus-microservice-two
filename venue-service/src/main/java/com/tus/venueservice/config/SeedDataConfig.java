package com.tus.venueservice.config;

import com.tus.venueservice.domain.Club;
import com.tus.venueservice.domain.Stadium;
import com.tus.venueservice.repository.ClubRepository;
import com.tus.venueservice.repository.StadiumRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedDataConfig {

    private static final Logger log = LoggerFactory.getLogger(SeedDataConfig.class);

    @Bean
    CommandLineRunner seedVenues(StadiumRepository stadiumRepository,
                                  ClubRepository clubRepository) {
        return args -> {
            if (stadiumRepository.count() == 0) {
                log.info("Seeding initial venue data...");

                // ID=1: referenced by event-service seed data (Oasis Reunion)
                stadiumRepository.save(new Stadium("Croke Park", 82300, false));
                stadiumRepository.save(new Stadium("Aviva Stadium", 51700, true));

                // ID=1 (clubs): referenced by event-service seed data (Coldplay)
                clubRepository.save(new Club("The National Stadium", 2000, true));
                clubRepository.save(new Club("3Arena", 14000, false));

                log.info("Venue seed data complete.");
            }
        };
    }
}
