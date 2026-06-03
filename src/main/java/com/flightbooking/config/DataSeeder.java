package com.flightbooking.config;

import com.flightbooking.model.Flight;
import com.flightbooking.repository.FlightRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the in-memory flight store with sample data at application startup.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final FlightRepository flightRepository;

    public DataSeeder(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    public void run(String... args) {
        seed("AI-202", "DEL", "BOM", 180);
        seed("6E-301", "BLR", "DEL", 150);
        seed("UK-835", "BOM", "GOA", 120);
        seed("SG-154", "HYD", "DEL", 160);
        seed("AI-101", "DEL", "JFK", 300);

        log.info("Seeded 5 sample flights into in-memory store");
    }

    private void seed(String flightNumber, String origin, String destination, int totalSeats) {
        flightRepository.save(new Flight(flightNumber, origin, destination, totalSeats));
    }
}
