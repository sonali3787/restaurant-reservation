package com.example.restaurantreservation.service;

import com.example.restaurantreservation.config.ReservationProperties;
import com.example.restaurantreservation.dto.*;
import com.example.restaurantreservation.entity.*;
import com.example.restaurantreservation.exception.*;
import com.example.restaurantreservation.repository.ReservationRepository;
import com.example.restaurantreservation.repository.RestaurantTableRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
public class ReservationService {
    private static final int SLOT_DURATION_MINUTES = 60;
    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final ReservationProperties properties;

    public ReservationService(ReservationRepository reservationRepository,
                              RestaurantTableRepository tableRepository,
                              ReservationProperties properties) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.properties = properties;
    }

    @Transactional
    public ReservationResponse book(CreateReservationRequest request) {
        validateSlot(request.startTime());
        validateDateTime(request.date(), request.startTime());
        RestaurantTable table;

        if (request.tableId() != null) {
            table = tableRepository.findById(request.tableId())
                    .orElseThrow(() -> new NotFoundException("Table not found: " + request.tableId()));
            validateCapacity(table, request.guestCount());
            ensureAvailable(table, request.date(), request.startTime());
        } else {
            table = findSmartAssignedTable(request.date(), request.startTime(), request.guestCount())
                    .orElseThrow(() -> new ConflictException("No suitable table is available for this party."));
        }

        try {
            Reservation reservation = reservationRepository.saveAndFlush(new Reservation(
                    table, request.date(), request.startTime(), request.guestCount(), request.customerName(),
                    request.customerPhone(), request.customerEmail(), request.specialRequest()));
            return toResponse(reservation);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Table was booked by another request. Please choose another table or slot.");
        }
    }

    @Transactional(readOnly = true)
    public ReservationResponse get(Long id) {
        return reservationRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));
    }

    @Transactional
    public void cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));
        if (reservation.getStatus() == ReservationStatus.CANCELLED) return;

        LocalDateTime slot = LocalDateTime.of(reservation.getReservationDate(), reservation.getStartTime());
        LocalDateTime deadline = slot.minusMinutes(properties.getCancellationMinutesBeforeSlot());
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new BadRequestException("Reservation can only be cancelled at least "
                    + properties.getCancellationMinutesBeforeSlot() + " minutes before the slot.");
        }
        reservation.cancel();
    }

    @Transactional(readOnly = true)
    public List<AvailableSlotResponse> availableSlots(LocalDate date) {
        if (date.isBefore(LocalDate.now())) throw new BadRequestException("Date cannot be in the past.");
        List<AvailableSlotResponse> result = new ArrayList<>();
        List<RestaurantTable> allTables = tableRepository.findAllByOrderBySeatingCapacityAscTableNumberAsc();
        for (LocalTime slot : properties.getSlots()) {
            Set<Long> bookedIds = new HashSet<>();
            reservationRepository.findByReservationDateAndStartTimeAndStatus(date, slot, ReservationStatus.ACTIVE)
                    .forEach(r -> bookedIds.add(r.getTable().getId()));
            List<TableResponse> available = allTables.stream().filter(t -> !bookedIds.contains(t.getId()))
                    .map(t -> new TableResponse(t.getId(), t.getTableNumber(), t.getSeatingCapacity(), t.getLocation()))
                    .toList();
            result.add(new AvailableSlotResponse(date, slot, slot.plusMinutes(SLOT_DURATION_MINUTES), available));
        }
        return result;
    }

    private Optional<RestaurantTable> findSmartAssignedTable(LocalDate date, LocalTime startTime, int guestCount) {
        return tableRepository.findAllByOrderBySeatingCapacityAscTableNumberAsc().stream()
                .filter(t -> t.getSeatingCapacity() >= guestCount)
                .filter(t -> !reservationRepository.existsByTableIdAndReservationDateAndStartTimeAndStatus(
                        t.getId(), date, startTime, ReservationStatus.ACTIVE))
                .findFirst();
    }

    private void ensureAvailable(RestaurantTable table, LocalDate date, LocalTime time) {
        if (reservationRepository.existsByTableIdAndReservationDateAndStartTimeAndStatus(
                table.getId(), date, time, ReservationStatus.ACTIVE)) {
            throw new ConflictException("Table " + table.getTableNumber() + " is already booked for this slot.");
        }
    }

    private void validateCapacity(RestaurantTable table, int guestCount) {
        if (guestCount > table.getSeatingCapacity()) {
            throw new BadRequestException("Guest count exceeds table capacity of " + table.getSeatingCapacity());
        }
    }

    private void validateSlot(LocalTime startTime) {
        if (!properties.getSlots().contains(startTime)) {
            throw new BadRequestException("Invalid slot. Allowed slots: " + properties.getSlots());
        }
    }

    private void validateDateTime(LocalDate date, LocalTime time) {
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Reservation date/time must be in the future.");
        }
    }

    private ReservationResponse toResponse(Reservation r) {
        RestaurantTable t = r.getTable();
        return new ReservationResponse(r.getId(), t.getId(), t.getTableNumber(), t.getSeatingCapacity(), t.getLocation(),
                r.getReservationDate(), r.getStartTime(), r.getStartTime().plusMinutes(SLOT_DURATION_MINUTES),
                r.getGuestCount(), r.getCustomerName(), r.getCustomerPhone(), r.getCustomerEmail(),
                r.getSpecialRequest(), r.getStatus());
    }
}
