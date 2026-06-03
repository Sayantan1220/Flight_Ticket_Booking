package com.flightbooking.service;

import com.flightbooking.dto.BookingRequest;
import com.flightbooking.dto.BookingResponse;
import com.flightbooking.exception.FlightFullException;
import com.flightbooking.exception.FlightNotFoundException;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.BookingRepository;
import com.flightbooking.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link BookingService}.
 * Uses real in-memory repositories (no mocking needed since
 * repositories are simple ConcurrentHashMap wrappers).
 */
class BookingServiceTest {

    private BookingService bookingService;
    private FlightRepository flightRepository;

    @BeforeEach
    void setUp() {
        flightRepository = new FlightRepository();
        BookingRepository bookingRepository = new BookingRepository();
        bookingService = new BookingService(flightRepository, bookingRepository);

        // Seed a test flight with 2 seats
        flightRepository.save(new Flight("TEST-100", "DEL", "BOM", 2));
    }

    @Test
    @DisplayName("Should successfully book a flight and return CONFIRMED status")
    void bookFlight_success() {
        BookingRequest request = new BookingRequest(
                "TEST-100", "Rahul Sharma", "rahul@example.com",
                LocalDate.now().plusDays(7)
        );

        BookingResponse response = bookingService.bookFlight(request);

        assertNotNull(response);
        assertTrue(response.getBookingReference().startsWith("BK-"));
        assertEquals("TEST-100", response.getFlightNumber());
        assertEquals("Rahul Sharma", response.getPassengerName());
        assertEquals("rahul@example.com", response.getEmail());
        assertEquals("CONFIRMED", response.getStatus());
        assertNotNull(response.getBookedAt());
    }

    @Test
    @DisplayName("Should throw FlightNotFoundException for unknown flight number")
    void bookFlight_flightNotFound() {
        BookingRequest request = new BookingRequest(
                "UNKNOWN-999", "Test User", "test@example.com",
                LocalDate.now().plusDays(7)
        );

        FlightNotFoundException ex = assertThrows(
                FlightNotFoundException.class,
                () -> bookingService.bookFlight(request)
        );
        assertEquals("UNKNOWN-999", ex.getFlightNumber());
    }

    @Test
    @DisplayName("Should prevent overbooking when flight is at full capacity")
    void bookFlight_preventOverbooking() {
        BookingRequest req1 = new BookingRequest(
                "TEST-100", "Passenger 1", "p1@example.com",
                LocalDate.now().plusDays(7)
        );
        BookingRequest req2 = new BookingRequest(
                "TEST-100", "Passenger 2", "p2@example.com",
                LocalDate.now().plusDays(7)
        );
        BookingRequest req3 = new BookingRequest(
                "TEST-100", "Passenger 3", "p3@example.com",
                LocalDate.now().plusDays(7)
        );

        // First two bookings should succeed (flight has 2 seats)
        bookingService.bookFlight(req1);
        bookingService.bookFlight(req2);

        // Third booking should be rejected
        FlightFullException ex = assertThrows(
                FlightFullException.class,
                () -> bookingService.bookFlight(req3)
        );
        assertEquals("TEST-100", ex.getFlightNumber());

        // Verify booked count did not exceed capacity after rollback
        Flight flight = flightRepository.findByFlightNumber("TEST-100").orElseThrow();
        assertEquals(2, flight.getBookedSeats().get());
        assertEquals(0, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should generate unique booking references for each booking")
    void bookFlight_uniqueReferences() {
        BookingRequest req1 = new BookingRequest(
                "TEST-100", "Passenger 1", "p1@example.com",
                LocalDate.now().plusDays(7)
        );
        BookingRequest req2 = new BookingRequest(
                "TEST-100", "Passenger 2", "p2@example.com",
                LocalDate.now().plusDays(7)
        );

        BookingResponse resp1 = bookingService.bookFlight(req1);
        BookingResponse resp2 = bookingService.bookFlight(req2);

        assertNotEquals(resp1.getBookingReference(), resp2.getBookingReference());
    }
}
