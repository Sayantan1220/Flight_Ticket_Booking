package com.flightbooking.service;

import com.flightbooking.dto.BookingRequest;
import com.flightbooking.dto.BookingResponse;
import com.flightbooking.exception.FlightFullException;
import com.flightbooking.exception.FlightNotFoundException;
import com.flightbooking.model.Booking;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.BookingRepository;
import com.flightbooking.repository.FlightRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Core booking service that orchestrates flight lookup,
 * capacity enforcement, and booking creation.
 */
@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;

    public BookingService(FlightRepository flightRepository, BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
    }

    /**
     * Books a flight ticket for the given request.
     *
     * <p><b>Overbooking prevention:</b> Uses an atomic increment-and-check
     * pattern on the flight's booked-seat counter. If the incremented count
     * exceeds total capacity, the counter is rolled back and a
     * {@link FlightFullException} is thrown.</p>
     *
     * @param request validated booking request
     * @return booking confirmation response
     * @throws FlightNotFoundException if the flight number is unknown
     * @throws FlightFullException     if the flight has no available seats
     */
    public BookingResponse bookFlight(BookingRequest request) {
        String flightNumber = request.getFlightNumber();

        // 1. Look up flight
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new FlightNotFoundException(flightNumber));

        // 2. Atomically attempt to reserve a seat
        int newBookedCount = flight.getBookedSeats().incrementAndGet();

        if (newBookedCount > flight.getTotalSeats()) {
            // Rollback — seat was not actually available
            flight.getBookedSeats().decrementAndGet();
            throw new FlightFullException(flightNumber);
        }

        // 3. Create and persist booking
        String bookingRef = generateBookingReference();

        Booking booking = new Booking(
                bookingRef,
                flightNumber,
                request.getPassengerName(),
                request.getEmail(),
                request.getTravelDate()
        );

        bookingRepository.save(booking);

        log.info("Booking confirmed: {} for flight {} | Seats remaining: {}",
                bookingRef, flightNumber, flight.getAvailableSeats());

        // 4. Build response
        return new BookingResponse(
                booking.getBookingReference(),
                booking.getFlightNumber(),
                booking.getPassengerName(),
                booking.getEmail(),
                booking.getTravelDate(),
                booking.getBookedAt(),
                "CONFIRMED"
        );
    }

    /**
     * Generates a short, human-readable booking reference.
     * Format: BK-xxxxxxxx (8-char hex from UUID).
     */
    private String generateBookingReference() {
        return "BK-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
