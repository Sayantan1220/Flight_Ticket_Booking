package com.flightbooking.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Outbound response payload returned after a successful booking.
 */
public class BookingResponse {

    private String bookingReference;
    private String flightNumber;
    private String passengerName;
    private String email;
    private LocalDate travelDate;
    private LocalDateTime bookedAt;
    private String status;

    public BookingResponse() {
    }

    public BookingResponse(String bookingReference, String flightNumber, String passengerName,
                           String email, LocalDate travelDate, LocalDateTime bookedAt, String status) {
        this.bookingReference = bookingReference;
        this.flightNumber = flightNumber;
        this.passengerName = passengerName;
        this.email = email;
        this.travelDate = travelDate;
        this.bookedAt = bookedAt;
        this.status = status;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public void setBookedAt(LocalDateTime bookedAt) {
        this.bookedAt = bookedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
