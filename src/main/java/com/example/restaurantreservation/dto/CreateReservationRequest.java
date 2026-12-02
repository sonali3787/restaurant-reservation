package com.example.restaurantreservation.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        Long tableId,
        @NotNull @FutureOrPresent LocalDate date,
        @NotNull LocalTime startTime,
        @NotNull @Min(1) Integer guestCount,
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Size(max = 30) String customerPhone,
        @Email @Size(max = 255) String customerEmail,
        @Size(max = 1000) String specialRequest
) {}
