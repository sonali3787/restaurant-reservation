package com.example.restaurantreservation.dto;

import com.example.restaurantreservation.entity.Location;

public record TableResponse(Long id, Integer tableNumber, Integer seatingCapacity, Location location) {}
