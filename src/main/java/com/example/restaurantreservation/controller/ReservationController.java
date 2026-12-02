package com.example.restaurantreservation.controller;

import com.example.restaurantreservation.dto.*;
import com.example.restaurantreservation.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;
    public ReservationController(ReservationService reservationService) { this.reservationService = reservationService; }

    @GetMapping("/available-slots")
    public List<AvailableSlotResponse> availableSlots(@RequestParam LocalDate date) {
        return reservationService.availableSlots(date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse book(@Valid @RequestBody CreateReservationRequest request) {
        return reservationService.book(request);
    }

    @GetMapping("/{id}")
    public ReservationResponse get(@PathVariable Long id) { return reservationService.get(id); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) { reservationService.cancel(id); }
}
