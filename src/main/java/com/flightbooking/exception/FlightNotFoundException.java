package com.flightbooking.exception;

/**
 * Thrown when a booking is attempted for a flight number
 * that does not exist in the system.
 */
public class FlightNotFoundException extends RuntimeException {

    private final String flightNumber;

    public FlightNotFoundException(String flightNumber) {
        super("Flight not found: " + flightNumber);
        this.flightNumber = flightNumber;
    }

    public String getFlightNumber() {
        return flightNumber;
    }
}
