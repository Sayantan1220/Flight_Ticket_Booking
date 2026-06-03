package com.flightbooking.repository;

import com.flightbooking.model.Flight;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory store for flight data backed by {@link ConcurrentHashMap}.
 */
@Repository
public class FlightRepository {

    private final ConcurrentMap<String, Flight> flights = new ConcurrentHashMap<>();

    /**
     * Saves a flight. Key is the flight number (case-sensitive).
     */
    public Flight save(Flight flight) {
        flights.put(flight.getFlightNumber(), flight);
        return flight;
    }

    /**
     * Finds a flight by its flight number.
     */
    public Optional<Flight> findByFlightNumber(String flightNumber) {
        return Optional.ofNullable(flights.get(flightNumber));
    }
}
