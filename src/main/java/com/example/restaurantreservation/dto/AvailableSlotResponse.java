package com.example.restaurantreservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record AvailableSlotResponse(LocalDate date, LocalTime startTime, LocalTime endTime,
                                    List<TableResponse> availableTables) {}
