package com.flightbooking.repository;

import com.flightbooking.model.Booking;
import org.springframework.stereotype.Repository;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory store for booking records backed by {@link ConcurrentHashMap}.
 */
@Repository
public class BookingRepository {

    private final ConcurrentMap<String, Booking> bookings = new ConcurrentHashMap<>();

    /**
     * Persists a booking. Key is the booking reference.
     */
    public Booking save(Booking booking) {
        bookings.put(booking.getBookingReference(), booking);
        return booking;
    }
}
