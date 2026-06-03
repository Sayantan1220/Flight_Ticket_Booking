package com.flightbooking.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a confirmed flight booking.
 */
public class Booking {

    private final String bookingReference;
    private final String flightNumber;
    private final String passengerName;
    private final String email;
    private final LocalDate travelDate;
    private final LocalDateTime bookedAt;

    public Booking(String bookingReference, String flightNumber, String passengerName,
                   String email, LocalDate travelDate) {
        this.bookingReference = bookingReference;
        this.flightNumber = flightNumber;
        this.passengerName = passengerName;
        this.email = email;
        this.travelDate = travelDate;
        this.bookedAt = LocalDateTime.now();
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }
}
