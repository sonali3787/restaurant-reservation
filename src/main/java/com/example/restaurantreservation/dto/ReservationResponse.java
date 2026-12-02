package com.example.restaurantreservation.dto;

import com.example.restaurantreservation.entity.Location;
import com.example.restaurantreservation.entity.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationResponse(
        Long reservationId, Long tableId, Integer tableNumber, Integer tableCapacity, Location location,
        LocalDate date, LocalTime startTime, LocalTime endTime, Integer guestCount,
        String customerName, String customerPhone, String customerEmail, String specialRequest,
        ReservationStatus status) {}
