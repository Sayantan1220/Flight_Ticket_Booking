package com.flightbooking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flightbooking.dto.BookingRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link BookingController} using MockMvc.
 * Boots the full Spring context with pre-seeded flight data.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BOOKING_URL = "/api/v1/bookings";

    @Test
    @DisplayName("POST /api/v1/bookings - 201 Created on valid request")
    void bookFlight_returnsCreated() throws Exception {
        BookingRequest request = new BookingRequest(
                "AI-202", "Rahul Sharma", "rahul@example.com",
                LocalDate.now().plusDays(10)
        );

        mockMvc.perform(post(BOOKING_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingReference").isNotEmpty())
                .andExpect(jsonPath("$.flightNumber").value("AI-202"))
                .andExpect(jsonPath("$.passengerName").value("Rahul Sharma"))
                .andExpect(jsonPath("$.email").value("rahul@example.com"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("POST /api/v1/bookings - 404 Not Found for unknown flight")
    void bookFlight_returnsNotFound() throws Exception {
        BookingRequest request = new BookingRequest(
                "FAKE-999", "Test User", "test@example.com",
                LocalDate.now().plusDays(10)
        );

        mockMvc.perform(post(BOOKING_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Flight not found: FAKE-999"));
    }

    @Test
    @DisplayName("POST /api/v1/bookings - 400 Bad Request on validation failure")
    void bookFlight_returnsBadRequest_onValidationFailure() throws Exception {
        // Empty body — all fields will fail validation
        String invalidJson = "{}";

        mockMvc.perform(post(BOOKING_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.fieldErrors").isNotEmpty());
    }

    @Test
    @DisplayName("POST /api/v1/bookings - 400 Bad Request on invalid email")
    void bookFlight_returnsBadRequest_onInvalidEmail() throws Exception {
        BookingRequest request = new BookingRequest(
                "AI-202", "Test User", "not-an-email",
                LocalDate.now().plusDays(10)
        );

        mockMvc.perform(post(BOOKING_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    @DisplayName("POST /api/v1/bookings - 400 Bad Request on past travel date")
    void bookFlight_returnsBadRequest_onPastDate() throws Exception {
        BookingRequest request = new BookingRequest(
                "AI-202", "Test User", "test@example.com",
                LocalDate.of(2020, 1, 1)
        );

        mockMvc.perform(post(BOOKING_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.travelDate").exists());
    }
}
