package com.example.restaurantreservation.dto;

import com.example.restaurantreservation.entity.Location;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateTableRequest(
        @NotNull @Min(1) Integer tableNumber,
        @NotNull @Min(1) Integer seatingCapacity,
        @NotNull Location location
) {}
