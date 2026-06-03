package com.flightbooking.model;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a flight with capacity tracking.
 * Uses {@link AtomicInteger} for booked-seat count to ensure
 * atomicity even under concurrent access.
 */
public class Flight {

    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final int totalSeats;
    private final AtomicInteger bookedSeats;

    public Flight(String flightNumber, String origin, String destination, int totalSeats) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.totalSeats = totalSeats;
        this.bookedSeats = new AtomicInteger(0);
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public AtomicInteger getBookedSeats() {
        return bookedSeats;
    }

    public int getAvailableSeats() {
        return totalSeats - bookedSeats.get();
    }
}
