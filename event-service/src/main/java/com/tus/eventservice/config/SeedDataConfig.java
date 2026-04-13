package com.tus.eventservice.config;

import com.tus.eventservice.domain.Event;
import com.tus.eventservice.domain.Ticket;
import com.tus.eventservice.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Configuration
public class SeedDataConfig {

    private static final Logger log = LoggerFactory.getLogger(SeedDataConfig.class);

    @Bean
    CommandLineRunner seedEvents(EventRepository eventRepository) {
        return args -> {
            if (eventRepository.count() == 0) {
                log.info("Seeding initial event data...");

                // venueId=1 matches the stadium seeded by venue-service
                Event oasis = new Event(
                        UUID.randomUUID(),
                        "Oasis Reunion",
                        1L,
                        "STADIUM",
                        LocalDateTime.now().plusMonths(2)
                );
                for (int i = 1; i <= 20; i++) {
                    oasis.addTicket(new Ticket(UUID.randomUUID(), new BigDecimal("50.00"), "A" + i));
                }
                eventRepository.save(oasis);

                Event coldplay = new Event(
                        UUID.randomUUID(),
                        "Coldplay World Tour",
                        2L,
                        "CLUB",
                        LocalDateTime.now().plusMonths(3)
                );
                for (int i = 1; i <= 10; i++) {
                    coldplay.addTicket(new Ticket(UUID.randomUUID(), new BigDecimal("35.00"), "B" + i));
                }
                eventRepository.save(coldplay);

                log.info("Event seed data complete.");
            }
        };
    }
}
