package com.flightbooking.exception;

/**
 * Thrown when a booking is attempted on a flight that has
 * reached its maximum seat capacity (overbooking prevention).
 */
public class FlightFullException extends RuntimeException {

    private final String flightNumber;

    public FlightFullException(String flightNumber) {
        super("Flight " + flightNumber + " is fully booked. No seats available.");
        this.flightNumber = flightNumber;
    }

    public String getFlightNumber() {
        return flightNumber;
    }
}
